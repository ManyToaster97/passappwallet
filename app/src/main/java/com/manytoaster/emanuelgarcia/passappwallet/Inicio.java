package com.manytoaster.emanuelgarcia.passappwallet;

import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.support.design.widget.FloatingActionButton;
import android.support.design.widget.Snackbar;
import android.support.v7.app.AlertDialog;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.support.design.widget.NavigationView;
import android.support.v4.view.GravityCompat;
import android.support.v4.widget.DrawerLayout;
import android.support.v7.app.ActionBarDrawerToggle;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

public class Inicio extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private static final String AES="AES";

    ListView listacontras;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_inicio);

        listacontras=findViewById(R.id.listaContrasenas);
        final ArrayList <byte[]> contras=new ArrayList<>();
        SqliteDb leer=new SqliteDb(this);
        SQLiteDatabase llenar=leer.getWritableDatabase();
        Cursor fila=llenar.rawQuery("SELECT*FROM CONTRASENAS",null);
        if(fila.moveToFirst()){
            do{
                contras.add(fila.getBlob(1));
            }while(fila.moveToNext());
        }
        llenar.close();

        ArrayAdapter<byte[]> adaptador=new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,contras);
        listacontras.setAdapter(adaptador);


        listacontras.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                byte[] contraseñaadquirida=contras.get(position);

                try{
                    //Encriptador
                    KeyGenerator keyGenerator=KeyGenerator.getInstance(AES);
                    keyGenerator.init(128);
                    SecretKey secretKey=keyGenerator.generateKey();
                    byte[] bytesSecretKey=secretKey.getEncoded();
                    SecretKeySpec secretKeySpec=new SecretKeySpec(bytesSecretKey, AES);
                    Cipher cipher= Cipher.getInstance(AES);
                    cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);
                    byte[] mensajeDesencriptado=cipher.doFinal(contraseñaadquirida);


                    AlertDialog.Builder ver=new AlertDialog.Builder(Inicio.this);

                    final TextView contrasena=new TextView(Inicio.this);
                    contrasena.setText(""+mensajeDesencriptado);

                    LinearLayout acomodar=new LinearLayout(Inicio.this);
                    acomodar.setOrientation(LinearLayout.VERTICAL);
                    acomodar.addView(contrasena);
                    ver.setView(acomodar);

                    ver.show();
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        });

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        FloatingActionButton fab = (FloatingActionButton) findViewById(R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                /*Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                        .setAction("Action", null).show();*/

                final AlertDialog registro = new AlertDialog.Builder(Inicio.this)
                        .setView(view)
                        .setPositiveButton("Guardar", null) //Set to null. We override the onclick
                        .setNegativeButton("Cancelar", null)
                        .setNeutralButton("Vaciar campos", null)
                        .create();

                final EditText pass=new EditText(Inicio.this);
                pass.setGravity(Gravity.CENTER_HORIZONTAL);
                pass.setInputType(InputType.TYPE_CLASS_TEXT);
                pass.setHint("Password");

                LinearLayout acomodar=new LinearLayout(Inicio.this);
                acomodar.setOrientation(LinearLayout.VERTICAL);
                acomodar.addView(pass);
                registro.setView(acomodar);

                registro.setCancelable(false);

                registro.setOnShowListener(new DialogInterface.OnShowListener() {

                    @Override
                    public void onShow(DialogInterface dialogInterface) {

                        Button positivo = (registro).getButton(AlertDialog.BUTTON_POSITIVE);
                        positivo.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {

                                try{
                                    //Encriptador
                                    KeyGenerator keyGenerator=KeyGenerator.getInstance(AES);
                                    keyGenerator.init(128);
                                    SecretKey secretKey=keyGenerator.generateKey();
                                    byte[] bytesSecretKey=secretKey.getEncoded();
                                    SecretKeySpec secretKeySpec=new SecretKeySpec(bytesSecretKey, AES);
                                    Cipher cipher= Cipher.getInstance(AES);
                                    cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);
                                    byte[] mensajeEncriptado=cipher.doFinal(pass.getText().toString().getBytes());

                                    SqliteDb sdb=new SqliteDb(getApplicationContext());
                                    SQLiteDatabase insertar=sdb.getWritableDatabase();
                                    ContentValues datos=new ContentValues();
                                    datos.put("Contrasenas_lista",mensajeEncriptado);
                                    insertar.insert("CONTRASENAS",null, datos);
                                    insertar.close();

                                    Toast.makeText(getApplicationContext(),"Contraseña registrada", Toast.LENGTH_SHORT).show();
                                }catch (Exception e){
                                    e.printStackTrace();
                                }

                                registro.dismiss();

                            }
                        });

                        Button neutral = (registro).getButton(AlertDialog.BUTTON_NEUTRAL);
                        neutral.setOnClickListener(new View.OnClickListener() {

                            @Override
                            public void onClick(View view) {
                                pass.setText("");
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

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);
    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.inicio, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();

        if (id == R.id.nav_camera) {
            // Handle the camera action
        } else if (id == R.id.nav_gallery) {

        } else if (id == R.id.nav_slideshow) {

        } else if (id == R.id.nav_manage) {

        } else if (id == R.id.nav_share) {

        } else if (id == R.id.nav_send) {

        }

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }
}
