package com.manytoaster.emanuelgarcia.passappwallet;

import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class Login extends AppCompatActivity {

    EditText txtUser, txtPass;
    Button btnRegistro, btnAcceso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        //this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,WindowManager.LayoutParams.FLAG_SECURE);

        setContentView(R.layout.activity_login);


        btnRegistro=findViewById(R.id.btnRegistrar);

        SqliteDb consulta=new SqliteDb(getApplicationContext());
        SQLiteDatabase bd=consulta.getReadableDatabase();
        Cursor fila=bd.rawQuery("SELECT*FROM USUARIOS", null);
        if(fila.moveToNext()){
            btnRegistro.setEnabled(false);
            Intent redireccion=new Intent(Login.this, Inicio.class);
            startActivity(redireccion);
            finish();
        }

        btnRegistro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final AlertDialog registro = new AlertDialog.Builder(Login.this)
                        .setView(v)
                        .setPositiveButton("Registrar", null) //Set to null. We override the onclick
                        .setNegativeButton("Cancelar", null)
                        .setNeutralButton("Vaciar campos", null)
                        .create();

                final EditText email=new EditText(Login.this);
                email.setGravity(Gravity.CENTER_HORIZONTAL);
                email.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
                email.setHint("Email");

                final TextView consejo=new TextView(Login.this);
                consejo.setText("For security, please insert password more than 4 words with special characters and numbers");

                final TextView espacio=new TextView(Login.this);
                espacio.setText("");

                final TextView medida=new TextView(Login.this);
                medida.setText("Password Length");
                medida.setGravity(Gravity.CENTER_HORIZONTAL);

                final EditText password=new EditText(Login.this);
                password.setGravity(Gravity.CENTER_HORIZONTAL);
                password.setInputType(InputType.TYPE_TEXT_VARIATION_PASSWORD);
                password.setHint("Password");
                password.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {

                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                        //Calcular la magnitud de la contraseña
                        calcularMagnitud(s.toString());
                    }

                    private void calcularMagnitud(String s) {
                        int upperChars=0, lowerChars=0, numbers=0, specialChars=0, otherChars=0, strengthPoints=0;
                        char c;
                        int passwordLength=s.length();
                        if(passwordLength==0){
                            medida.setText("Invalid Password");
                            medida.setTextColor(Color.RED);
                            return;
                        }
                        //If password length is <= 5 set strengthPoints=1
                        if (passwordLength <= 5) {
                            strengthPoints =1;
                        }
                        //If password length is >5 and <= 10 set strengthPoints=2
                        else if (passwordLength <= 10) {
                            strengthPoints = 2;
                        }
                        //If password length is >10 set strengthPoints=3
                        else
                            strengthPoints = 3;
                        // Loop through the characters of the password
                        for (int i = 0; i < passwordLength; i++) {
                            c = s.charAt(i);
                            // If password contains lowercase letters
                            // then increase strengthPoints by 1
                            if (c >= 'a' && c <= 'z') {
                                if (lowerChars == 0) strengthPoints++;
                                lowerChars = 1;
                            }
                            // If password contains uppercase letters
                            // then increase strengthPoints by 1
                            else if (c >= 'A' && c <= 'Z') {
                                if (upperChars == 0) strengthPoints++;
                                upperChars = 1;
                            }
                            // If password contains numbers
                            // then increase strengthPoints by 1
                            else if (c >= '0' && c <= '9') {
                                if (numbers == 0) strengthPoints++;
                                numbers = 1;
                            }
                            // If password contains _ or @
                            // then increase strengthPoints by 1
                            else if (c == '_' || c == '@') {
                                if (specialChars == 0) strengthPoints += 1;
                                specialChars = 1;
                            }
                            // If password contains any other special chars
                            // then increase strengthPoints by 1
                            else {
                                if (otherChars == 0) strengthPoints += 2;
                                otherChars = 1;
                            }
                        }

                        if (strengthPoints <= 3)
                        {
                            medida.setText("Password Strength : LOW");
                            medida.setTextColor(Color.RED);
                        }
                        else if (strengthPoints <= 6) {
                            medida.setText("Password Strength : MEDIUM");
                            medida.setTextColor(Color.YELLOW);
                        }
                        else if (strengthPoints <= 9){
                            medida.setText("Password Strength : HIGH");
                            medida.setTextColor(Color.GREEN);
                        }
                    }
                });

                LinearLayout acomodar=new LinearLayout(Login.this);
                acomodar.setOrientation(LinearLayout.VERTICAL);
                acomodar.addView(email);
                acomodar.addView(password);
                acomodar.addView(consejo);
                acomodar.addView(espacio);
                acomodar.addView(medida);
                registro.setView(acomodar);

                registro.setCancelable(false);

                registro.setOnShowListener(new DialogInterface.OnShowListener() {

                    @Override
                    public void onShow(DialogInterface dialogInterface) {

                        Button positivo = (registro).getButton(AlertDialog.BUTTON_POSITIVE);
                        positivo.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                SqliteDb sdb=new SqliteDb(getApplicationContext());
                                SQLiteDatabase insertar=sdb.getWritableDatabase();
                                ContentValues datos=new ContentValues();
                                datos.put("Usuario",email.getText().toString());
                                datos.put("Contrasena",password.getText().toString());
                                insertar.insert("USUARIOS",null, datos);
                                insertar.close();
                                registro.dismiss();

                                Toast.makeText(getApplicationContext(),"Usuario registrado", Toast.LENGTH_SHORT).show();

                                Intent redireccion=new Intent(Login.this, Login.class);
                                startActivity(redireccion);
                                finish();
                            }
                        });

                        Button neutral = (registro).getButton(AlertDialog.BUTTON_NEUTRAL);
                        neutral.setOnClickListener(new View.OnClickListener() {

                            @Override
                            public void onClick(View view) {
                                email.setText("");
                                password.setText("");
                            }
                        });

                        Button negativo = (registro).getButton(AlertDialog.BUTTON_NEGATIVE);
                        negativo.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                registro.dismiss();
                            }
                        });
                    }
                });
                registro.show();
            }
        });

        btnAcceso=findViewById(R.id.btnAcceder);
        btnAcceso.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
    }
}
