package com.pira.ccloud.ui.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.pira.ccloud.R
import com.pira.ccloud.data.model.FontSettings
import com.pira.ccloud.data.model.FontType
import com.pira.ccloud.utils.StorageUtils

object FontManager {
    private var vazirmatnFontFamily: FontFamily? = null

    val Vazirmatn: FontFamily by lazy {
        FontFamily(
            Font(R.font.vazirmatn_thin, FontWeight.Thin),
            Font(R.font.vazirmatn_extralight, FontWeight.ExtraLight),
            Font(R.font.vazirmatn_light, FontWeight.Light),
            Font(R.font.vazirmatn_regular, FontWeight.Normal),
            Font(R.font.vazirmatn_medium, FontWeight.Medium),
            Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
            Font(R.font.vazirmatn_bold, FontWeight.Bold),
            Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold),
            Font(R.font.vazirmatn_black, FontWeight.Black)
        )
    }

    fun loadFontFamily(context: Context, fontType: FontType): FontFamily {
        return when (fontType) {
            FontType.DEFAULT,
            FontType.VAZIRMATN -> Vazirmatn
        }
    }
}

@Composable
fun rememberFontSettings(): FontSettings {
    val context = androidx.compose.ui.platform.LocalContext.current
    return remember { StorageUtils.loadFontSettings(context) }
}