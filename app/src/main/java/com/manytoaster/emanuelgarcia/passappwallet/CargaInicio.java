package com.manytoaster.emanuelgarcia.passappwallet;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Handler;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.TextView;

public class CargaInicio extends AppCompatActivity {

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);//Quita la barra de notificaciones
        //this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,WindowManager.LayoutParams.FLAG_SECURE); //Evita la captura de pantalla

        setContentView(R.layout.activity_carga_inicio);

        //Version APK
        TextView txtVer = findViewById(R.id.txtVer);
        String version = "1.0"; //Default
        try {
            PackageInfo packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            version = packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        txtVer.setText("Ver. " + version);

        //Cambiar estilo del texto
        Typeface face=Typeface.createFromAsset(getAssets(),"fonts/Rubik-BoldItalic.ttf");
        txtVer.setTypeface(face);

        int duracion_splash = 5000;
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent traslado = new Intent(CargaInicio.this, Login.class);
                startActivity(traslado);
                finish();
            }
        }, duracion_splash);
    }
}