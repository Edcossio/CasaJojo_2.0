package com.example.jojoaplicacion.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.jojoaplicacion.data.local.dao.ComandaDao
import com.example.jojoaplicacion.data.local.dao.MenuDao
import com.example.jojoaplicacion.data.local.dao.PerfilDao
import com.example.jojoaplicacion.data.local.dao.ProductoDao
import com.example.jojoaplicacion.data.local.entity.ClientePerfilEntity
import com.example.jojoaplicacion.data.local.entity.ComandaEntity
import com.example.jojoaplicacion.data.local.entity.ComandaItemEntity
import com.example.jojoaplicacion.data.local.entity.MenuEntity
import com.example.jojoaplicacion.data.local.entity.ProductoEntity

@Database(
    entities = [
        ProductoEntity::class,
        MenuEntity::class,
        ClientePerfilEntity::class,
        ComandaEntity::class,
        ComandaItemEntity::class
    ],
    version = 6,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productoDao(): ProductoDao
    abstract fun menuDao(): MenuDao
    abstract fun perfilDao(): PerfilDao
    abstract fun comandaDao(): ComandaDao

    companion object {
        fun crear(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "jojo_database")
                .addMigrations(MIGRACION_2_3, MIGRACION_3_4, MIGRACION_4_5, MIGRACION_5_6)
                .fallbackToDestructiveMigrationFrom(1) // la v1 era el esquema antiguo de prototipo
                .build()
    }
}