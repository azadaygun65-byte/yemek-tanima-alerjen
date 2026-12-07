package com.yam.yemektanima.recete

import org.json.JSONArray
import org.json.JSONObject

data class Malzeme(val ad: String, val baziTariflerde: Boolean)

data class Recete(
    val sinif: String,
    val ad: String,
    val kategori: String,
    val malzemeler: List<Malzeme>,
    val kaynaklar: List<String>,
)

/** Bir alerjen grubu ve onu getiren malzemeler. kesin=false ise yalnızca bazı tariflerde geçen malzemelerden gelir. */
data class OlasiAlerjen(val grup: String, val malzemeler: List<String>, val kesin: Boolean)

/**
 * İki tablolu reçete veritabanı: yemek -> malzeme ve malzeme -> alerjen.
 * Alerjenler görüntüden değil, bu iki tablonun birleştirilmesinden türetilir.
 */
class ReceteDb(json: String) {
    private val receteler: Map<String, Recete>
    private val malzemeAlerjen: Map<String, List<String>>

    init {
        val kok = JSONObject(json)
        malzemeAlerjen = kok.getJSONObject("malzeme_alerjen").eslestir { ma, ad -> ma.getJSONArray(ad).metinler() }
        receteler = kok.getJSONObject("yemekler").eslestir { yemekler, sinif ->
            val y = yemekler.getJSONObject(sinif)
            Recete(
                sinif = sinif,
                ad = y.getString("ad"),
                kategori = y.getString("kategori"),
                malzemeler = y.getJSONArray("malzemeler").nesneler().map {
                    Malzeme(it.getString("ad"), it.optBoolean("bazi_tariflerde", false))
                },
                kaynaklar = y.getJSONArray("kaynaklar").metinler(),
            )
        }
    }

    fun recete(sinif: String): Recete? = receteler[sinif]

    /** Model sınıf adını okunur yemek adına çevirir (ör. Pirinc_Pilav -> Pirinç Pilavı). */
    fun yemekAdi(sinif: String): String = receteler[sinif]?.ad ?: sinif.replace('_', ' ')

    /** Yemeğin üst kategorisi (Çorba / Ana yemek / Yardımcı yemek). */
    fun kategori(sinif: String): String? = receteler[sinif]?.kategori

    fun alerjenler(sinif: String): List<OlasiAlerjen> {
        val r = receteler[sinif] ?: return emptyList()
        val gruplar = linkedMapOf<String, MutableList<Malzeme>>()
        for (m in r.malzemeler) {
            for (g in malzemeAlerjen[m.ad].orEmpty()) gruplar.getOrPut(g) { mutableListOf() } += m
        }
        return gruplar.map { (g, ms) ->
            OlasiAlerjen(g, ms.map { it.ad }, kesin = ms.any { !it.baziTariflerde })
        }
    }
}

private fun <T> JSONObject.eslestir(donustur: (JSONObject, String) -> T): Map<String, T> =
    keys().asSequence().associateWith { donustur(this, it) }

private fun JSONArray.metinler(): List<String> = List(length()) { getString(it) }

private fun JSONArray.nesneler(): List<JSONObject> = List(length()) { getJSONObject(it) }
