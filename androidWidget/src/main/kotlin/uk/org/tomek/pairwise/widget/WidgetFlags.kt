package uk.org.tomek.pairwise.widget

import uk.org.tomek.pairwise.domain.model.WidgetCurrencies

/** Maps a currency code to the bundled rectangular flag drawable. */
internal object WidgetFlags {

    fun resourceFor(code: String): Int = when (WidgetCurrencies.flagCode(code)) {
        "us" -> R.drawable.flag_us
        "eu" -> R.drawable.flag_eu
        "gb" -> R.drawable.flag_gb
        "jp" -> R.drawable.flag_jp
        "ch" -> R.drawable.flag_ch
        "ca" -> R.drawable.flag_ca
        "au" -> R.drawable.flag_au
        "nz" -> R.drawable.flag_nz
        "cn" -> R.drawable.flag_cn
        "hk" -> R.drawable.flag_hk
        "sg" -> R.drawable.flag_sg
        "in" -> R.drawable.flag_in
        "se" -> R.drawable.flag_se
        "no" -> R.drawable.flag_no
        "dk" -> R.drawable.flag_dk
        "pl" -> R.drawable.flag_pl
        "cz" -> R.drawable.flag_cz
        "hu" -> R.drawable.flag_hu
        "tr" -> R.drawable.flag_tr
        "za" -> R.drawable.flag_za
        "br" -> R.drawable.flag_br
        "mx" -> R.drawable.flag_mx
        "ae" -> R.drawable.flag_ae
        "sa" -> R.drawable.flag_sa
        "kr" -> R.drawable.flag_kr
        "th" -> R.drawable.flag_th
        "id" -> R.drawable.flag_id
        "my" -> R.drawable.flag_my
        "ph" -> R.drawable.flag_ph
        "il" -> R.drawable.flag_il
        "ro" -> R.drawable.flag_ro
        "bg" -> R.drawable.flag_bg
        "is" -> R.drawable.flag_is
        else -> R.drawable.ic_flag_unknown
    }
}
