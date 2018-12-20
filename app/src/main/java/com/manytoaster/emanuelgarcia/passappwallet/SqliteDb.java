package com.manytoaster.emanuelgarcia.passappwallet;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class SqliteDb extends SQLiteOpenHelper {

    SqliteDb(Context context){
       super(context, "passappwalletbd", null, 2);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE USUARIOS(ClaveUsuario INTEGER PRIMARY KEY AUTOINCREMENT, Usuario TEXT, Contrasena TEXT)");

        db.execSQL("CREATE TABLE CONTRASENAS(idPass INTEGER PRIMARY KEY AUTOINCREMENT, Contrasenas_lista TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS USUARIOS");
        db.execSQL("DROP TABLE IF EXISTS CONTRASENAS");

        onCreate(db);
    }
}
