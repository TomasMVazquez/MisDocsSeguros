# Room generates and loads LibraryDatabase_Impl by name; the entities stay as they are for the schema.
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
