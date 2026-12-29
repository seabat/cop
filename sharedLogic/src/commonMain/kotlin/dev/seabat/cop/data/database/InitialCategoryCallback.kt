package dev.seabat.cop.data.database

import androidx.room.RoomDatabase
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import dev.seabat.cop.domain.model.Category

/**
 * 種類が1件もなければ、初期値を入れる
 *
 * 「その他」は削除できないため、一度入れた後に0件になることはない。onCreate は DB を作り直したときに
 * 呼ばれないため、開くたびに確かめる
 */
internal class InitialCategoryCallback : RoomDatabase.Callback() {
    override fun onOpen(connection: SQLiteConnection) {
        val others = names.mapIndexed { index, name -> "(${Category.OTHER_ID + 1 + index}, '$name')" }
        val values = (listOf("(${Category.OTHER_ID}, 'その他')") + others).joinToString()
        connection.execSQL(
            "INSERT INTO categories (id, name) SELECT column1, column2 FROM (VALUES $values) " +
                "WHERE NOT EXISTS (SELECT 1 FROM categories)"
        )
    }

    private companion object {
        val names =
            listOf(
                "ケーキ",
                "タルト・パイ",
                "シュークリーム",
                "プリン・ゼリー",
                "チョコレート",
                "焼き菓子",
                "パフェ",
                "アイス・ジェラート",
                "ドーナツ",
                "和菓子",
                "かき氷"
            )
    }
}
