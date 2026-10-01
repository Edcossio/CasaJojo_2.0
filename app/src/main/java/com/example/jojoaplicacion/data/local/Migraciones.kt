package com.example.jojoaplicacion.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase


/** v5 -> v6: cada ítem recuerda con qué menú se armó (null = a la carta). */
val MIGRACION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE comanda_items ADD COLUMN menuId INTEGER")
    }
}

/**
 * v4 -> v5: introduce los tipos de menú.
 * - Crea `menus` a partir de los precios distintos que tenían las proteínas (4600 → Clásico, 4800 → Premium).
 * - Enlaza cada proteína a su menú y deja su `precio` como precio individual (3000, placeholder editable).
 * - Agregados/ensaladas que estaban en 0 pasan a 1500 (placeholder editable): ya tienen precio a la carta.
 */
val MIGRACION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS menus (" +
                    "idMenu INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nombre TEXT NOT NULL, " +
                    "precio INTEGER NOT NULL, disponible INTEGER NOT NULL, minAgregados INTEGER NOT NULL, " +
                    "maxAgregados INTEGER NOT NULL, incluyeEnsalada INTEGER NOT NULL, " +
                    "incluyePostre INTEGER NOT NULL, incluyeBebida INTEGER NOT NULL)"
        )
        db.execSQL("ALTER TABLE productos ADD COLUMN menuId INTEGER")
        db.execSQL(
            "INSERT INTO menus (nombre, precio, disponible, minAgregados, maxAgregados, incluyeEnsalada, incluyePostre, incluyeBebida) " +
                    "SELECT CASE precio WHEN 4600 THEN 'Menú Clásico' WHEN 4800 THEN 'Menú Premium' ELSE 'Menú $' || precio END, " +
                    "precio, 1, 1, 2, 1, 0, 0 FROM productos WHERE categoria = 'PROTEINA' GROUP BY precio"
        )
        db.execSQL(
            "UPDATE productos SET menuId = (SELECT idMenu FROM menus WHERE menus.precio = productos.precio) " +
                    "WHERE categoria = 'PROTEINA'"
        )
        db.execSQL("UPDATE productos SET precio = 3000 WHERE categoria = 'PROTEINA'")
        db.execSQL("UPDATE productos SET precio = 1500 WHERE categoria IN ('AGREGADO','ENSALADA') AND precio = 0")
    }
}

val MIGRACION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE productos_nueva (" +
                    "idProducto INTEGER NOT NULL, nombre TEXT NOT NULL, categoria TEXT NOT NULL, " +
                    "precio INTEGER NOT NULL, disponible INTEGER NOT NULL, PRIMARY KEY(idProducto))"
        )
        db.execSQL(
            "INSERT INTO productos_nueva (idProducto, nombre, categoria, precio, disponible) " +
                    "SELECT idProducto, nombre, categoria, precio, disponible FROM productos"
        )
        db.execSQL("DROP TABLE productos")
        db.execSQL("ALTER TABLE productos_nueva RENAME TO productos")
    }
}
/** v2 -> v3: token de idempotencia, marca de actualización, ids de producto por ítem e índices. */
val MIGRACION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE comandas ADD COLUMN token TEXT NOT NULL DEFAULT ''")
        db.execSQL("UPDATE comandas SET token = 'legacy-' || idComanda")
        db.execSQL("ALTER TABLE comandas ADD COLUMN actualizadaEn INTEGER NOT NULL DEFAULT 0")
        db.execSQL("UPDATE comandas SET actualizadaEn = creadaEn")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_comandas_token ON comandas(token)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_comandas_horaRetiro ON comandas(horaRetiro)")
        db.execSQL("ALTER TABLE comanda_items ADD COLUMN productoIds TEXT NOT NULL DEFAULT ''")
    }

}