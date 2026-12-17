package com.app.foodcustomer.data.local.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Migrates the existing FoodCustomer database from version 1 to version 2.
val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(db: SupportSQLiteDatabase) {

        // Creates the new restaurant table with the actual backend fields.
        db.execSQL(
            """
            CREATE TABLE restaurants_new (
                id TEXT NOT NULL,
                businessName TEXT NOT NULL,
                open INTEGER NOT NULL,
                createdAt INTEGER NOT NULL,
                updatedAt INTEGER NOT NULL,
                PRIMARY KEY(id)
            )
            """.trimIndent()
        )

        // Preserves existing restaurant names and IDs where possible.
        db.execSQL(
            """
            INSERT INTO restaurants_new (
                id,
                businessName,
                open,
                createdAt,
                updatedAt
            )
            SELECT
                id,
                name,
                CASE
                    WHEN lower(CAST(isAvailable AS TEXT)) IN ('true', '1')
                    THEN 1
                    ELSE 0
                END,
                0,
                0
            FROM restaurants
            """.trimIndent()
        )

        // Replaces the old restaurant table.
        db.execSQL("DROP TABLE restaurants")

        // Gives the new table its final name.
        db.execSQL(
            "ALTER TABLE restaurants_new RENAME TO restaurants"
        )

        // Creates the new menu table with all backend food properties.
        db.execSQL(
            """
            CREATE TABLE menu_items_new (
                id TEXT NOT NULL,
                restaurantId TEXT NOT NULL,
                name TEXT NOT NULL,
                description TEXT NOT NULL,
                category TEXT NOT NULL,
                imageUrl TEXT,
                price REAL NOT NULL,
                available INTEGER NOT NULL,
                preparationTimeMinutes INTEGER,
                createdAt INTEGER NOT NULL,
                updatedAt INTEGER NOT NULL,
                PRIMARY KEY(id)
            )
            """.trimIndent()
        )

        // Preserves existing menu items and their locally stored data.
        db.execSQL(
            """
            INSERT INTO menu_items_new (
                id,
                restaurantId,
                name,
                description,
                category,
                imageUrl,
                price,
                available,
                preparationTimeMinutes,
                createdAt,
                updatedAt
            )
            SELECT
                id,
                restaurantId,
                name,
                description,
                '',
                imageUrl,
                price,
                isAvailable,
                NULL,
                lastUpdatedAt,
                lastUpdatedAt
            FROM menu_items
            """.trimIndent()
        )

        // Removes the old menu table.
        db.execSQL("DROP TABLE menu_items")

        // Gives the new menu table its final name.
        db.execSQL(
            "ALTER TABLE menu_items_new RENAME TO menu_items"
        )

        // Recreates the restaurant lookup index.
        db.execSQL(
            """
            CREATE INDEX index_menu_items_restaurantId
            ON menu_items(restaurantId)
            """.trimIndent()
        )
    }
}

// Migrates the database from version 2 to version 3.
val MIGRATION_2_3 = object : Migration(2, 3) {

    override fun migrate(db: SupportSQLiteDatabase) {

        // Creates the table used to store unsynchronized orders.
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS pending_orders (
                id TEXT NOT NULL,
                ownerKey TEXT NOT NULL,
                restaurantId TEXT NOT NULL,
                requestJson TEXT NOT NULL,
                createdAt INTEGER NOT NULL,
                lastError TEXT,
                PRIMARY KEY(id)
            )
            """.trimIndent()
        )

        // Creates an index for retrieving one customer's pending orders.
        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS index_pending_orders_ownerKey
            ON pending_orders(ownerKey)
            """.trimIndent()
        )

        // Creates an index for sorting pending orders by creation time.
        db.execSQL(
            """
            CREATE INDEX IF NOT EXISTS index_pending_orders_createdAt
            ON pending_orders(createdAt)
            """.trimIndent()
        )
    }
}