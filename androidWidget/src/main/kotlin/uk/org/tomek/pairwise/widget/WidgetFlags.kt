package uk.org.tomek.pairwise.widget

import uk.org.tomek.pairwise.domain.model.WidgetCurrencies

/** Maps a currency code to the bundled rectangular flag drawable. */
internal object WidgetFlags {

    private val FlagDrawables = mapOf(
        "us" to R.drawable.flag_us,
        "eu" to R.drawable.flag_eu,
        "gb" to R.drawable.flag_gb,
        "jp" to R.drawable.flag_jp,
        "ch" to R.drawable.flag_ch,
        "ca" to R.drawable.flag_ca,
        "au" to R.drawable.flag_au,
        "nz" to R.drawable.flag_nz,
        "cn" to R.drawable.flag_cn,
        "hk" to R.drawable.flag_hk,
        "sg" to R.drawable.flag_sg,
        "in" to R.drawable.flag_in,
        "se" to R.drawable.flag_se,
        "no" to R.drawable.flag_no,
        "dk" to R.drawable.flag_dk,
        "pl" to R.drawable.flag_pl,
        "cz" to R.drawable.flag_cz,
        "hu" to R.drawable.flag_hu,
        "tr" to R.drawable.flag_tr,
        "za" to R.drawable.flag_za,
        "br" to R.drawable.flag_br,
        "mx" to R.drawable.flag_mx,
        "ae" to R.drawable.flag_ae,
        "sa" to R.drawable.flag_sa,
        "kr" to R.drawable.flag_kr,
        "th" to R.drawable.flag_th,
        "id" to R.drawable.flag_id,
        "my" to R.drawable.flag_my,
        "ph" to R.drawable.flag_ph,
        "il" to R.drawable.flag_il,
        "ro" to R.drawable.flag_ro,
        "bg" to R.drawable.flag_bg,
        "is" to R.drawable.flag_is,
    )

    fun resourceFor(code: String): Int = FlagDrawables[WidgetCurrencies.flagCode(code)] ?: R.drawable.ic_flag_unknown
}
