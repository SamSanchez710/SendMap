package com.example.sendmap;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;

public class activity_explorador extends AppCompatActivity {

    //Permisos
    private ActivityResultLauncher<String> requestPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explorador);
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        startActivity(new Intent(this, MontanaActivity.class));
                    } else {
                        Toast.makeText(this, "Permiso de ubicación no otorgado", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    public void irMontana(View view) {
        requestPermissionLauncher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION);
    }

    public void selva(View view){
        Intent obj = new Intent(this,SelvaActivity.class);
        startActivity(obj);
    }

    public void playa(View view){
        Intent obj = new Intent(this,PlayaActivity.class);
        startActivity(obj);
    }

    public void caminata(View view){
        Intent obj = new Intent(this,CaminataActivity.class);
        startActivity(obj);
    }

    public void volver(View view){
        Intent obj = new Intent(this,MainActivity.class);
        startActivity(obj);
    }


}
