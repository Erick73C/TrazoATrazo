package com.example.trazoatrazo.data

import com.example.trazoatrazo.R
import com.example.trazoatrazo.domain.model.Memory
import com.example.trazoatrazo.domain.model.MemoryCategory

val memoriesList: List<Memory> = listOf(

    // ── Personales ─────────────────────────────────────────────────
    ///Mejoras la ortografia, porque es muy mala jajajaja
    Memory(
        id          = 1,
        drawableRes = R.drawable.foto_contigo,
        title       = "Una foto muy especial 💜",
        description = "Un momento especial que guardo siempre en el corazón. Gracias por estar.",
        category    = MemoryCategory.PERSONAL
    ),
    Memory(
        id          = 2,
        drawableRes = R.drawable.foto_grupal_dos,
        title       = "Foto grupal 💜",
        description = "Otra foto, con los mejores gestores empresariales que conoci, y el de recursos humanos (bryan) jaja",
        category    = MemoryCategory.PERSONAL
    ),
    Memory(
        id          = 3,
        drawableRes = R.drawable.foto_grupal_uno,
        title       = "La foto de servicios T 💜",
        description = "Nuestra foto todos juntos, servicios T por siempre 💙",
        category    = MemoryCategory.PERSONAL
    ),
    Memory(
        id          = 4,
        drawableRes = R.drawable.imagen_final,
        title       = "Un recuerdo muy especial📷💜 ",
        description = "Una amistad que siempre apreciare, gracias por ser siempre una gran amiga, tqm  🤍",
        category    = MemoryCategory.PERSONAL
    ),

    // ── Inovatec ──────────────────────────────────────────────────────────────
    Memory(
        id          = 5,
        drawableRes = R.drawable.recuerdo_foto_equipo_inovatec,
        title       = "Equipo Inovatec 🚀",
        description = "El equipo increíble de servicios T. que tuve la suerte de poder ser parte del equipo",
        category    = MemoryCategory.INOVATEC
    ),
    Memory(
        id          = 6,
        drawableRes = R.drawable.recuerdo_trofeo_inovatec,
        title       = "Trofeo Inovatec 🏆",
        description = "El reconocimiento a tanto esfuerzo y dedicación. " +
                "Me acuerdo que te lo regale porque ganaste la etapa regional en el 2024, me alegro mucho que pasaras a la estapa nacional, " +
                "y por eso te hice este programa que te gusto mucho tambien, jajaja, muchas felicidades",
        category    = MemoryCategory.INOVATEC
    ),

    // ── Programas ─────────────────────────────────────────────────────────────
    Memory(
        id          = 7,
        drawableRes = R.drawable.recuerdo_primer_programa,
        title       = "Primer programa 🎨",
        description = "El primer paso siempre es el más especial. Aquí empezó todo, una imagen mas clara de lo que fue el primero de muchos programas :O",
        category    = MemoryCategory.PROGRAMAS
    ),
    Memory(
        id          = 8,
        drawableRes = R.drawable.recuerdo_img_primerprograma,
        title       = "Inicio del programa 🎯",
        description = "Me acuerdo mucho de ete, porque es el inicio de un monton de programas que valen mucho, " +
                "y bueno paso de ser un girasol a una app entera que espero si te guste",
        category    = MemoryCategory.PROGRAMAS
    ),
    Memory(
        id          = 9,
        drawableRes = R.drawable.recuerdo_programa_programa_girasol_dos,
        title       = "Programa Girasol 🌻",
        description = "El segundo programa que te hice, fueron dias despues del primero que te hice, y igual te avia gustado mucho el como quedo",
        category    = MemoryCategory.PROGRAMAS
    ),
    Memory(
        id          = 10,
        drawableRes = R.drawable.recuerdo_programa_ramo_girasoles,
        title       = "Ramo de girasoles 💐",
        description = "Un programa de un ramo de girasoles, de los ultimos programa que te llegue a hacer",
        category    = MemoryCategory.PROGRAMAS
    ),
    Memory(
        id          = 11,
        drawableRes = R.drawable.recuerdo_programa_rosa,
        title       = "Programa Rosa 🌹",
        description = "Un programa que creo nunca te mostre, pero bueno igual aqui te lo dejo como un recuerdo",
        category    = MemoryCategory.PROGRAMAS
    ),
    Memory(
        id          = 12,
        drawableRes = R.drawable.recuerdo_programa_sanvalentin,
        title       = "San Valentín 💝",
        description = "Programa del dia del 14 de febrero que les hice",
        category    = MemoryCategory.PROGRAMAS
    ),

    // ── Detalles especiales ───────────────────────────────────────────────────
    Memory(
        id          = 13,
        drawableRes = R.drawable.recuerdo_carta_y_flor_de_cumpleanos,
        title       = "Carta de cumpleaños 🌸",
        description = "Una pequeña carta y una flor, que te di por tu cumpleaños, me acuerdo que te gusto mucho, y me alegro mucho que fuera asi ",
        category    = MemoryCategory.ESPECIALES
    ),
    Memory(
        id          = 14,
        drawableRes = R.drawable.recuerdo_flow_tejida,
        title       = "Flor tejida 🧶",
        description = "Un regalo que te di, como en el 2024, te lo di, para que lo tuvieras de recuerdo",
        category    = MemoryCategory.ESPECIALES
    ),
    Memory(
        id          = 15,
        drawableRes = R.drawable.recuerdo_llavero_girasol,
        title       = "Llavero girasol 🌻",
        description = "un pequeño girasol que te regale, porque te gustan mucho los girasoles",
        category    = MemoryCategory.ESPECIALES
    ),
    Memory(
        id = 16,
        drawableRes = R.drawable.recuerdo_inovatec_servicios_t,
        title = "Programa de Servicos T 🤎",
        description =  "Este fue el proyecto de servicios T, me encanto mucho hacerlo. " +
                "pero sobre todo Trabar con ustedes, un recuerdo muy bonito que me llevo de ustedes y de ti :) ",
        category = MemoryCategory.INOVATEC
    ),
    Memory(
        id = 17,
        drawableRes = R.drawable.recuerdo_programa_arte_en_codigo,
        title = "Arte en codigo 🎨",
        description =  "Este fue el primer prototipo de la app que queria hacerte desde un principio, que me tomo mucho tiempo crear, para llegar a esta aplicacion",
        category = MemoryCategory.PROGRAMAS
    ),
    Memory(
        id = 18,
        drawableRes = R.drawable.recuerdo_programa_pastel_de_cumpleanos_uno,
        title = "Programa pastel de cumpleaños 🎂",
        description =  "El segundo programa de pastel de cumpleaños, que queria mejorar por el primero que te di jajajaja, y te hice este, con mas detalles jajaa",
        category = MemoryCategory.PROGRAMAS
    ),
    Memory(
      id = 19,
        drawableRes = R.drawable.recuerdo_programa_ecoclean,
        title = "Pagina web Ecoclean ♻️",
        description = "Una pagina web que me pidieron hacer para una tarea, que me gusto hacer para ustedes",
        category = MemoryCategory.PROGRAMAS
    ),
    Memory(
        id = 20,
        drawableRes = R.drawable.recuero_especial_tortuga,
        title = "Figura de tortuga",
        description = "Me acuerdo de este pequeño regalo que te di, " +
                "porque me acuerdo que no estabas en el salon y te lo deje en tu lugar como regalo, y te gusto mucho el regalo, jajaja, muy bonito",
        category = MemoryCategory.ESPECIALES
    )
)