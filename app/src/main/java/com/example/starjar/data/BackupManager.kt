package com.example.starjar.data

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

enum class RestoreResult { OK, INVALID, TOO_NEW }

/**
 * Backup = one .zip with data.json (every table as text) and a photos/ folder.
 * Restore reads and checks the WHOLE file first; only then is anything replaced, in one
 * database transaction, so a damaged file can never leave half-restored data.
 */
class BackupManager(private val context: Context, private val db: StarJarDatabase) {
    private val dao = db.backupDao()
    private val photoDir get() = File(context.filesDir, "item_photos")

    suspend fun export(out: OutputStream) = withContext(Dispatchers.IO) {
        val children = dao.children()
        val items = dao.items()

        val root = JSONObject()
            .put("format", FORMAT)
            .put("dbVersion", DB_VERSION)
            .put("createdAt", System.currentTimeMillis())
            .put("children", array(children) { c ->
                JSONObject().put("id", c.id).put("name", c.name).put("avatarId", c.avatarId)
                    .put("photoPath", nullable(c.photoPath?.let { File(it).name }))
            })
            .put("transactions", array(dao.transactions()) { t ->
                JSONObject().put("id", t.id).put("amount", t.amount).put("reason", nullable(t.reason))
                    .put("type", t.type.name).put("timestamp", t.timestamp)
            })
            .put("items", array(items) { i ->
                JSONObject().put("id", i.id).put("nameAr", i.nameAr).put("nameEn", i.nameEn)
                    .put("starPrice", i.starPrice).put("imageType", i.imageType.name)
                    .put("imageRef", if (i.imageType == ImageType.GALLERY) File(i.imageRef).name else i.imageRef)
                    .put("audioRef", nullable(i.audioRef)).put("isActive", i.isActive)
            })
            .put("orders", array(dao.orders()) { o ->
                JSONObject().put("id", o.id).put("itemId", o.itemId).put("status", o.status.name)
                    .put("createdAt", o.createdAt).put("updatedAt", o.updatedAt)
            })
            .put("actions", array(dao.actions()) { a ->
                JSONObject().put("id", a.id).put("nameEn", a.nameEn).put("nameAr", a.nameAr)
                    .put("iconKey", a.iconKey).put("stars", a.stars).put("isActive", a.isActive)
            })
            .put("completions", array(dao.completions()) { c ->
                JSONObject().put("id", c.id).put("actionId", c.actionId).put("day", c.day)
                    .put("status", c.status.name).put("createdAt", c.createdAt)
            })
            .put("goals", array(dao.goals()) { g ->
                JSONObject().put("id", g.id).put("titleEn", g.titleEn).put("titleAr", g.titleAr)
                    .put("iconKey", g.iconKey).put("targetCount", g.targetCount).put("rewardStars", g.rewardStars)
                    .put("actionId", nullable(g.actionId)).put("startDay", g.startDay)
                    .put("manualProgress", g.manualProgress).put("status", g.status.name)
            })
            .put("adventures", array(dao.adventures()) { a ->
                JSONObject().put("id", a.id).put("lengthStars", a.lengthStars).put("startEarned", a.startEarned)
                    .put("characterKey", a.characterKey).put("chosenOptionId", nullable(a.chosenOptionId))
                    .put("status", a.status.name).put("createdAt", a.createdAt)
            })
            .put("treasureOptions", array(dao.treasureOptions()) { o ->
                JSONObject().put("id", o.id).put("adventureId", o.adventureId).put("titleEn", o.titleEn)
                    .put("titleAr", o.titleAr).put("iconKey", o.iconKey)
            })
            .put("stickers", array(dao.stickers()) { s ->
                JSONObject().put("id", s.id).put("kindKey", s.kindKey).put("titleEn", s.titleEn)
                    .put("titleAr", s.titleAr).put("iconKey", s.iconKey).put("earnedAt", s.earnedAt)
                    .put("seen", s.seen).put("gift", s.gift)
            })

        val photoNames = buildSet {
            children.mapNotNull { it.photoPath }.forEach { add(File(it).name) }
            items.filter { it.imageType == ImageType.GALLERY }.forEach { add(File(it.imageRef).name) }
        }
        ZipOutputStream(out).use { zip ->
            zip.putNextEntry(ZipEntry("data.json"))
            zip.write(root.toString().toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            for (name in photoNames) {
                val file = File(photoDir, name)
                if (file.isFile) {
                    zip.putNextEntry(ZipEntry("photos/$name"))
                    file.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
        }
    }

    suspend fun restore(input: InputStream): RestoreResult = withContext(Dispatchers.IO) {
        val temp = File(context.cacheDir, "restore_tmp")
        try {
            temp.deleteRecursively()
            temp.mkdirs()

            // 1. Read the whole file into memory / a temp folder. Nothing is changed yet.
            var jsonText: String? = null
            ZipInputStream(input).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (entry.name == "data.json") {
                        jsonText = zip.readBytes().toString(Charsets.UTF_8)
                    } else if (entry.name.startsWith("photos/") && !entry.isDirectory) {
                        val fileName = File(entry.name).name // drops any folders: no path tricks
                        if (SAFE_NAME.matches(fileName)) {
                            File(temp, fileName).outputStream().use { zip.copyTo(it) }
                        }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }

            // 2. Check and parse everything. Any problem throws and nothing is touched.
            val root = JSONObject(jsonText ?: return@withContext RestoreResult.INVALID)
            val format = root.optInt("format", -1)
            if (format < 1) return@withContext RestoreResult.INVALID
            if (format > FORMAT) return@withContext RestoreResult.TOO_NEW
            val snapshot = parse(root)

            // 3. Bring the photos in, then replace the data in one transaction.
            photoDir.mkdirs()
            val names = snapshot.photoNames
            for (name in names) {
                val source = File(temp, name)
                if (source.isFile) source.copyTo(File(photoDir, name), overwrite = true)
            }
            db.withTransaction {
                dao.clearTransactions(); dao.clearOrders(); dao.clearCompletions(); dao.clearGoals()
                dao.clearTreasureOptions(); dao.clearAdventures(); dao.clearStickers()
                dao.clearItems(); dao.clearActions(); dao.clearChildren()
                dao.insertChildren(snapshot.children)
                dao.insertTransactions(snapshot.transactions)
                dao.insertItems(snapshot.items)
                dao.insertOrders(snapshot.orders)
                dao.insertActions(snapshot.actions)
                dao.insertCompletions(snapshot.completions)
                dao.insertGoals(snapshot.goals)
                dao.insertAdventures(snapshot.adventures)
                dao.insertTreasureOptions(snapshot.treasureOptions)
                dao.insertStickers(snapshot.stickers)
            }

            // 4. Photos that are no longer used are removed.
            photoDir.listFiles()?.filter { it.isFile && it.name !in names }?.forEach { it.delete() }
            RestoreResult.OK
        } catch (e: Exception) {
            RestoreResult.INVALID
        } finally {
            temp.deleteRecursively()
        }
    }

    private class Snapshot(
        val children: List<Child>, val transactions: List<StarTransaction>, val items: List<ShopItem>,
        val orders: List<Order>, val actions: List<DailyAction>, val completions: List<ActionCompletion>,
        val goals: List<Goal>, val adventures: List<Adventure>, val treasureOptions: List<TreasureOption>,
        val stickers: List<Sticker>, val photoNames: Set<String>
    )

    private fun parse(root: JSONObject): Snapshot {
        fun <T> list(key: String, build: (JSONObject) -> T): List<T> {
            val array = root.optJSONArray(key) ?: return emptyList()
            return List(array.length()) { build(array.getJSONObject(it)) }
        }
        fun JSONObject.text(key: String): String? = if (isNull(key)) null else getString(key)
        fun JSONObject.long(key: String): Long? = if (isNull(key)) null else getLong(key)
        fun photoPath(name: String?): String? = name?.let { File(photoDir, File(it).name).absolutePath }

        val children = list("children") {
            Child(it.getLong("id"), it.getString("name"), it.getInt("avatarId"), photoPath(it.text("photoPath")))
        }
        val items = list("items") {
            val type = ImageType.valueOf(it.getString("imageType"))
            val ref = it.getString("imageRef")
            ShopItem(
                it.getLong("id"), it.getString("nameAr"), it.getString("nameEn"), it.getInt("starPrice"),
                type, if (type == ImageType.GALLERY) photoPath(ref)!! else ref,
                it.text("audioRef"), it.getBoolean("isActive")
            )
        }
        val names = buildSet {
            children.mapNotNull { it.photoPath }.forEach { add(File(it).name) }
            items.filter { it.imageType == ImageType.GALLERY }.forEach { add(File(it.imageRef).name) }
        }
        return Snapshot(
            children = children,
            transactions = list("transactions") {
                StarTransaction(
                    it.getLong("id"), it.getInt("amount"), it.text("reason"),
                    TransactionType.valueOf(it.getString("type")), it.getLong("timestamp")
                )
            },
            items = items,
            orders = list("orders") {
                Order(
                    it.getLong("id"), it.getLong("itemId"), OrderStatus.valueOf(it.getString("status")),
                    it.getLong("createdAt"), it.getLong("updatedAt")
                )
            },
            actions = list("actions") {
                DailyAction(
                    it.getLong("id"), it.getString("nameEn"), it.getString("nameAr"),
                    it.getString("iconKey"), it.getInt("stars"), it.getBoolean("isActive")
                )
            },
            completions = list("completions") {
                ActionCompletion(
                    it.getLong("id"), it.getLong("actionId"), it.getLong("day"),
                    CompletionStatus.valueOf(it.getString("status")), it.getLong("createdAt")
                )
            },
            goals = list("goals") {
                Goal(
                    it.getLong("id"), it.getString("titleEn"), it.getString("titleAr"), it.getString("iconKey"),
                    it.getInt("targetCount"), it.getInt("rewardStars"), it.long("actionId"),
                    it.getLong("startDay"), it.getInt("manualProgress"), GoalStatus.valueOf(it.getString("status"))
                )
            },
            adventures = list("adventures") {
                Adventure(
                    it.getLong("id"), it.getInt("lengthStars"), it.getInt("startEarned"),
                    it.getString("characterKey"), it.long("chosenOptionId"),
                    AdventureStatus.valueOf(it.getString("status")), it.getLong("createdAt")
                )
            },
            treasureOptions = list("treasureOptions") {
                TreasureOption(
                    it.getLong("id"), it.getLong("adventureId"), it.getString("titleEn"),
                    it.getString("titleAr"), it.getString("iconKey")
                )
            },
            stickers = list("stickers") {
                Sticker(
                    it.getLong("id"), it.getString("kindKey"), it.getString("titleEn"), it.getString("titleAr"),
                    it.getString("iconKey"), it.getLong("earnedAt"), it.getBoolean("seen"), it.getBoolean("gift")
                )
            },
            photoNames = names
        )
    }

    private fun <T> array(list: List<T>, build: (T) -> JSONObject): JSONArray {
        val array = JSONArray()
        list.forEach { array.put(build(it)) }
        return array
    }

    private fun nullable(value: Any?): Any = value ?: JSONObject.NULL

    companion object {
        const val FORMAT = 1
        const val DB_VERSION = 4
        private val SAFE_NAME = Regex("[A-Za-z0-9._-]+")
    }
}
