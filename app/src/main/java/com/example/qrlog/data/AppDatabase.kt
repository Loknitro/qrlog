package com.example.qrlog.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.qrlog.model.Categoria
import com.example.qrlog.model.Item

@Database(
    entities = [Categoria::class, Item::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun itemDao(): ItemDao
    abstract fun categoriaDao(): CategoriaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. Cria a tabela de categorias e seu índice único
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS categorias (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        nome TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_categorias_nome ON categorias (nome)"
                )

                // 2. Migra os nomes de categorias já existentes na tabela itens
                db.execSQL(
                    "INSERT OR IGNORE INTO categorias (nome) SELECT DISTINCT categoria FROM itens"
                )

                // 3. Cria a nova tabela itens com ForeignKey e coluna dataAquisicao
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS itens_novo (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        nome TEXT NOT NULL,
                        categoriaId INTEGER NOT NULL,
                        codigo TEXT NOT NULL,
                        quantidade INTEGER NOT NULL,
                        dataAquisicao TEXT,
                        FOREIGN KEY(categoriaId) REFERENCES categorias(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )

                // 4. Copia os dados preservando os itens antigos
                db.execSQL(
                    """
                    INSERT INTO itens_novo (id, nome, categoriaId, codigo, quantidade, dataAquisicao)
                    SELECT i.id, i.nome, c.id, i.codigo, i.quantidade, NULL
                    FROM itens i
                    INNER JOIN categorias c ON i.categoria = c.nome
                    """.trimIndent()
                )

                // 5. Substitui a tabela antiga e recria os índices
                db.execSQL("DROP TABLE itens")
                db.execSQL("ALTER TABLE itens_novo RENAME TO itens")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_itens_codigo ON itens (codigo)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_itens_categoriaId ON itens (categoriaId)")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "qr_log.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}