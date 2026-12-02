package br.com.rb8.rbcinecam

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun FilmSettingsDialog(settings:FilmSettings,onChange:(FilmSettings)->Unit,onDismiss:()->Unit,
    onConfirm:(()->Unit)?=null) {
    AlertDialog(onDismissRequest=onDismiss,title={Text("RB Film Engine")},
        text={Column(Modifier.heightIn(max=300.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Row(Modifier.horizontalScroll(rememberScrollState())) {
                FilmProfile.entries.forEach { p ->
                    FilterChip(selected=settings.profile==p,onClick={onChange(settings.copy(profile=p))},
                        label={Text(p.label)},modifier=Modifier.padding(end=4.dp))
                }
            }
            Text("Formato: ${settings.profile.aspect}:1 • intensidade ${(settings.strength*100).toInt()}%")
            Slider(value=settings.strength,onValueChange={onChange(settings.copy(strength=it))})
            Text("Granulação ${(settings.grain*100).toInt()}%")
            Slider(value=settings.grain,onValueChange={onChange(settings.copy(grain=it))})
            Text("Halation ${(settings.halation*100).toInt()}%")
            Slider(value=settings.halation,onValueChange={onChange(settings.copy(halation=it))})
            Text("Instabilidade mecânica ${(settings.weave*100).toInt()}%")
            Slider(value=settings.weave,onValueChange={onChange(settings.copy(weave=it))})
            if(onConfirm==null) Row(verticalAlignment=Alignment.CenterVertically) {
                Text("Renderizar após REC",Modifier.weight(1f))
                Switch(checked=settings.automatic,onCheckedChange={onChange(settings.copy(automatic=it))})
            }
            Text("Emulação SDR por GPU na exportação. O original permanece intacto. O visor é a captura digital.")
        }},
        confirmButton={TextButton(onClick=onConfirm?:onDismiss){Text(if(onConfirm==null)"Pronto" else "Exportar MP4")}},
        dismissButton={if(onConfirm!=null) TextButton(onClick=onDismiss){Text("Cancelar")}})
}

@Composable
fun FilmBadge(settings:FilmSettings,enabled:Boolean,onClick:()->Unit) {
    Surface(onClick=onClick,enabled=enabled,shape=RoundedCornerShape(6.dp),color=Color(0xFF33291C)) {
        Text("${settings.profile.label} • ${settings.profile.aspect}:1",color=Color(0xFFFFC36A),
            modifier=Modifier.padding(horizontal=9.dp,vertical=5.dp))
    }
}
