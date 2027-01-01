package com.alsalah.hayat.data.repo

import android.content.Context
import com.alsalah.hayat.data.model.AdhkarCategory
import com.alsalah.hayat.data.model.CityInfo
import com.alsalah.hayat.data.model.DhikrItem
import com.alsalah.hayat.data.model.Hadith
import com.alsalah.hayat.data.prefs.AppPrefs
import org.json.JSONArray

object ContentRepository {
    @Volatile
    private var hadithsCache: List<Hadith>? = null

    @Volatile
    private var adhkarCache: List<AdhkarCategory>? = null

    @Volatile
    private var citiesCache: List<CityInfo>? = null

    private val shortTasbihList = listOf(
        "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
        "سُبْحَانَ اللَّهِ الْعَظِيمِ",
        "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
        "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
        "اللَّهُ أَكْبَرُ كَبِيرًا",
        "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ",
        "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
        "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ"
    )

    fun getHadiths(context: Context): List<Hadith> {
        hadithsCache?.let { return it }
        val json = context.assets.open("data/hadith.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(json)
        val list = buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    Hadith(
                        id = obj.getInt("id"),
                        text = obj.getString("text"),
                        category = obj.getString("category"),
                        source = obj.getString("source"),
                        narrator = obj.optString("narrator", "")
                    )
                )
            }
        }
        hadithsCache = list
        return list
    }

    fun getHadithCategories(context: Context): List<String> {
        val cats = getHadiths(context).map { it.category }.distinct().sorted()
        return listOf("الكل") + cats
    }

    fun getCurrentHadith(context: Context): Hadith {
        val prefs = AppPrefs(context)
        val all = getHadiths(context)
        val cat = prefs.selectedHadithCategory
        val pool = if (cat == "الكل") all else all.filter { it.category == cat }.ifEmpty { all }
        val idx = ((prefs.currentHadithIndex % pool.size) + pool.size) % pool.size
        return pool[idx]
    }

    fun advanceHadith(context: Context): Hadith {
        val prefs = AppPrefs(context)
        prefs.currentHadithIndex = prefs.currentHadithIndex + 1
        return getCurrentHadith(context)
    }

    fun getCurrentWidgetDhikr(context: Context): String {
        val prefs = AppPrefs(context)
        val idx = ((prefs.currentDhikrIndex % shortTasbihList.size) + shortTasbihList.size) % shortTasbihList.size
        return shortTasbihList[idx]
    }

    fun advanceWidgetDhikr(context: Context): String {
        val prefs = AppPrefs(context)
        prefs.currentDhikrIndex = prefs.currentDhikrIndex + 1
        return getCurrentWidgetDhikr(context)
    }

    fun getAdhkarCategories(context: Context): List<AdhkarCategory> {
        adhkarCache?.let { return it }
        val json = context.assets.open("data/adhkar.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(json)
        val list = buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val itemsArr = obj.getJSONArray("items")
                val items = buildList {
                    for (j in 0 until itemsArr.length()) {
                        val io = itemsArr.getJSONObject(j)
                        add(
                            DhikrItem(
                                text = io.getString("text"),
                                count = io.optInt("count", 1),
                                virtue = io.optString("virtue", "")
                            )
                        )
                    }
                }
                add(
                    AdhkarCategory(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        subtitle = obj.optString("subtitle", ""),
                        items = items
                    )
                )
            }
        }
        adhkarCache = list
        return list
    }

    fun getCities(context: Context): List<CityInfo> {
        citiesCache?.let { return it }
        val json = context.assets.open("data/cities.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(json)
        val list = buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    CityInfo(
                        name = obj.getString("name"),
                        country = obj.getString("country"),
                        lat = obj.getDouble("lat"),
                        lon = obj.getDouble("lon"),
                        tz = obj.getString("tz"),
                        method = obj.optString("method", "EGYPT")
                    )
                )
            }
        }
        citiesCache = list
        return list
    }
}
