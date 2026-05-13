package com.sante.priceindex.ui.common

import androidx.annotation.DrawableRes
import com.sante.priceindex.R
import com.sante.priceindex.data.model.MarketPrice

@DrawableRes
fun produceImageRes(price: MarketPrice): Int = produceImageRes(price.id.ifBlank { price.name })

@DrawableRes
fun produceImageRes(nameOrId: String): Int {
    val key = nameOrId.lowercase().replace(" ", "_").replace("-", "_")
    return when {
        "tomato" in key -> R.drawable.produce_photo_tomato
        "onion" in key -> R.drawable.produce_photo_onion
        "potato" in key -> R.drawable.produce_photo_potato
        "cabbage" in key -> R.drawable.produce_photo_cabbage
        "brinjal" in key || "eggplant" in key -> R.drawable.produce_photo_brinjal
        "chilli" in key || "chili" in key -> R.drawable.produce_photo_green_chilli
        "coriander" in key || "cilantro" in key -> R.drawable.produce_photo_coriander
        "apple" in key -> R.drawable.produce_photo_apple
        "banana" in key -> R.drawable.produce_photo_banana
        else -> R.drawable.produce_photo_vegetable
    }
}