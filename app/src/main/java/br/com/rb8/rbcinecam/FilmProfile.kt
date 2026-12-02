package br.com.rb8.rbcinecam

/** Aesthetic starting points, not physical sensor or film stock measurements. */
enum class FilmProfile(val label:String, val aspect:Float, private val r:Float,
    private val g:Float, private val b:Float, private val c:Float) {
    EIGHT("8 mm",1.33f,1.13f,1.02f,.76f,.18f),
    SUPER8("Super 8",1.33f,1.10f,.99f,.83f,.14f),
    SIXTEEN("16 mm",1.37f,1.05f,1.01f,.92f,.12f),
    SUPER16("Super 16",1.66f,1.03f,1.04f,.95f,.09f),
    THIRTYFIVE("35 mm",2.39f,1.06f,1f,.94f,.07f),
    LARGE70("65/70 mm",2.20f,1.025f,1.01f,.98f,.04f),
    IMAX("IMAX 15/70 (estética)",1.43f,1.01f,1.02f,.99f,.03f);

    private fun scale(value:Float,strength:Float)=1f+(value-1f)*strength.coerceIn(0f,1f)
    fun red(strength:Float)=scale(r,strength)
    fun green(strength:Float)=scale(g,strength)
    fun blue(strength:Float)=scale(b,strength)
    fun contrast(strength:Float)=c*strength.coerceIn(0f,1f)
    fun grainAmount(strength:Float):Float = when(this) {
        EIGHT -> .115f
        SUPER8 -> .095f
        SIXTEEN -> .074f
        SUPER16 -> .060f
        THIRTYFIVE -> .038f
        LARGE70 -> .022f
        IMAX -> .016f
    } * strength.coerceIn(0f,1f)
    val grainSize:Float get()=when(this) {
        EIGHT,SUPER8 -> 3.5f
        SIXTEEN,SUPER16 -> 2.2f
        THIRTYFIVE -> 1.4f
        else -> 1f
    }
}
data class FilmSettings(val profile:FilmProfile=FilmProfile.THIRTYFIVE,
    val strength:Float=.75f, val automatic:Boolean=true,
    val grain:Float=.65f,val halation:Float=.25f,val weave:Float=0f)
fun filmFrameSeed(timestampUs:Long):Float = ((timestampUs.coerceAtLeast(0L)/1000L)%4096L).toFloat()
