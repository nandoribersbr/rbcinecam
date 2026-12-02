package br.com.rb8.rbcinecam

import android.content.Context
import android.opengl.GLES20
import androidx.media3.common.VideoFrameProcessingException
import androidx.media3.common.util.GlProgram
import androidx.media3.common.util.GlUtil
import androidx.media3.common.util.Size
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.GlEffect
import androidx.media3.effect.GlShaderProgram

/** GPU texture effects on each rendered frame; camera original stays untouched. */
@androidx.annotation.OptIn(UnstableApi::class)
class FilmTextureEffect(private val settings:FilmSettings):GlEffect {
    override fun toGlShaderProgram(context:Context,useHdr:Boolean):GlShaderProgram =
        try { FilmTextureProgram(settings,useHdr) }
        catch(ex:Exception) { throw VideoFrameProcessingException(ex) }
    override fun isNoOp(inputWidth:Int,inputHeight:Int):Boolean =
        settings.grain<=0f && settings.halation<=0f && settings.weave<=0f
}

@androidx.annotation.OptIn(UnstableApi::class)
private class FilmTextureProgram(private val settings:FilmSettings,useHdr:Boolean):
    BaseGlShaderProgram(useHdr,1) {
    private val program=GlProgram(VERTEX,FRAGMENT)
    private var width=1
    private var height=1
    init {
        program.setBufferAttribute("aPosition",floatArrayOf(-1f,-1f,1f,-1f,-1f,1f,1f,1f),2)
    }
    override fun configure(inputWidth:Int,inputHeight:Int):Size {
        width=inputWidth; height=inputHeight
        return Size(width,height)
    }
    override fun drawFrame(inputTexId:Int,presentationTimeUs:Long) {
        try {
            program.use()
            program.setSamplerTexIdUniform("uTexture",inputTexId,0)
            program.setFloatUniform("uSeed",filmFrameSeed(presentationTimeUs))
            program.setFloatsUniform("uPixel",floatArrayOf(1f/width,1f/height))
            program.setFloatUniform("uGrain",settings.profile.grainAmount(settings.grain))
            program.setFloatUniform("uGrainSize",settings.profile.grainSize*(height/1080f).coerceAtLeast(.7f))
            program.setFloatUniform("uHalation",settings.halation.coerceIn(0f,1f)*.24f)
            program.setFloatUniform("uWeave",settings.weave.coerceIn(0f,1f)*.006f)
            program.bindAttributesAndUniforms()
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP,0,4)
            GlUtil.checkGlError()
        } catch(ex:Exception) { throw VideoFrameProcessingException(ex,presentationTimeUs) }
    }
    override fun release() {
        try { program.delete() } finally { super.release() }
    }
    companion object {
        private const val VERTEX="""
            attribute vec2 aPosition;
            varying vec2 vUv;
            void main() {
                gl_Position=vec4(aPosition,0.0,1.0);
                vUv=aPosition*0.5+0.5;
            }
        """
        private const val FRAGMENT="""
            precision highp float;
            uniform sampler2D uTexture;
            uniform float uSeed;
            uniform vec2 uPixel;
            uniform float uGrain;
            uniform float uGrainSize;
            uniform float uHalation;
            uniform float uWeave;
            varying vec2 vUv;
            float noise(vec2 p) {
                vec3 q=fract(vec3(p.xyx)*0.1031);
                q+=dot(q,q.yzx+33.33);
                return fract((q.x+q.y)*q.z);
            }
            float bright(vec2 p) {
                vec3 s=texture2D(uTexture,clamp(p,0.0,1.0)).rgb;
                return smoothstep(0.65,1.0,dot(s,vec3(0.2126,0.7152,0.0722)));
            }
            void main() {
                vec2 offset=vec2(noise(vec2(uSeed,3.0)),noise(vec2(uSeed,19.0)))-0.5;
                vec2 uv=(vUv-0.5)*(1.0-uWeave*2.0)+0.5+offset*uWeave;
                vec3 color=texture2D(uTexture,uv).rgb;
                if(uHalation>0.0) {
                    vec2 d=uPixel*5.0;
                    float halo=(bright(uv+vec2(d.x,0.0))+bright(uv-vec2(d.x,0.0))
                        +bright(uv+vec2(0.0,d.y))+bright(uv-vec2(0.0,d.y)))*0.25;
                    float glow=max(0.0,halo-bright(uv)*0.5);
                    color+=vec3(1.0,0.23,0.07)*glow*uHalation*(1.0-color);
                }
                float lum=dot(color,vec3(0.2126,0.7152,0.0722));
                vec2 cell=floor(gl_FragCoord.xy/uGrainSize);
                float grain=(noise(cell+vec2(uSeed*7.0,uSeed*13.0))-0.5)*2.0;
                color+=grain*uGrain*(0.25+0.75*(1.0-abs(2.0*lum-1.0)));
                gl_FragColor=vec4(clamp(color,0.0,1.0),1.0);
            }
        """
    }
}
