package br.com.rb8.rbcinecam

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Contrast
import androidx.media3.effect.Presentation
import androidx.media3.effect.RgbAdjustment
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import java.io.File
import java.util.UUID
import android.os.Handler
import android.os.Looper
import kotlin.concurrent.thread

/** Export a new MP4; never modify the captured source. One job per process. */
@androidx.annotation.OptIn(UnstableApi::class)
object FilmExporter {
    private var active:Transformer?=null
    private var busy=false
    fun export(context:Context, source:Uri, settings:FilmSettings, onResult:(Result<Uri>)->Unit) {
        if(busy) { onResult(Result.failure(IllegalStateException("Já existe uma exportação em andamento"))); return }
        val app=context.applicationContext
        val temp=File(app.cacheDir,"film-${UUID.randomUUID()}.mp4")
        val main=Handler(Looper.getMainLooper())
        busy=true
        fun finish(result:Result<Uri>) {
            temp.delete()
            active=null
            busy=false
            onResult(result)
        }
        try {
            val p=settings.profile
            val strength=settings.strength
            val effects=Effects(emptyList(),listOf(
                RgbAdjustment.Builder().setRedScale(p.red(strength))
                    .setGreenScale(p.green(strength)).setBlueScale(p.blue(strength)).build(),
                Contrast(p.contrast(strength)),
                FilmTextureEffect(settings),
                Presentation.createForAspectRatio(p.aspect,Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP)
            ))
            val item=EditedMediaItem.Builder(MediaItem.fromUri(source)).setEffects(effects).build()
            val transformer=Transformer.Builder(app).addListener(object:Transformer.Listener {
                override fun onCompleted(composition:Composition,exportResult:ExportResult) {
                    thread(name="film-publish") {
                        val result=runCatching {
                            check(temp.length()>0L) { "Arquivo renderizado vazio" }
                            val resolver=app.contentResolver
                            val values=ContentValues().apply {
                                put(MediaStore.Video.Media.DISPLAY_NAME,"RBCineCam_FILM_${p.name}_${System.currentTimeMillis()}.mp4")
                                put(MediaStore.Video.Media.MIME_TYPE,"video/mp4")
                                put(MediaStore.Video.Media.RELATIVE_PATH,"Movies/RBCineCam")
                                put(MediaStore.Video.Media.IS_PENDING,1)
                            }
                            val destination=checkNotNull(resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,values))
                            try {
                                checkNotNull(resolver.openOutputStream(destination)).use { out -> temp.inputStream().use { it.copyTo(out) } }
                                check(resolver.update(destination,ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING,0) },null,null)>0)
                                destination
                            } catch(ex:Exception) {
                                resolver.delete(destination,null,null)
                                throw ex
                            }
                        }
                        main.post { finish(result) }
                    }
                }
                override fun onError(composition:Composition,exportResult:ExportResult,exportException:ExportException) {
                    finish(Result.failure(exportException))
                }
            }).build()
            active=transformer
            transformer.start(item,temp.absolutePath)
        } catch(ex:Exception) { finish(Result.failure(ex)) }
    }
}
