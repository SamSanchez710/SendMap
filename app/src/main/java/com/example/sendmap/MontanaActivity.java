package com.example.sendmap;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;

public class MontanaActivity extends AppCompatActivity {

    TextView etiqueta;
    MapView mapView;
    private LocationManager locationManager;
    private LocationListener locationListener;

    // Coordenadas de las montañas
    GeoPoint[] montanas = {
            new GeoPoint(19.1744, -99.6933), // Nevado de Toluca
            new GeoPoint(19.1676, -98.6261), // Iztaccíhuatl
            new GeoPoint(19.0286, -98.6211), // Popocatépetl
            new GeoPoint(19.2300, -98.0330), // Malinche
            new GeoPoint(19.0294, -97.2694), // Pico de Orizaba
            new GeoPoint(25.6300, -100.3042), // Cerro de la Silla
            new GeoPoint(24.4000, -107.0000), // Sierra Madre Occidental
            new GeoPoint(24.0000, -98.0000),  // Sierra Madre Oriental
            new GeoPoint(19.5147, -103.6225), // Volcán de Colima
            new GeoPoint(19.4417, -103.6450), // Nevado de Colima
            new GeoPoint(16.9300, -93.1000),  // Cañón del Sumidero
            new GeoPoint(30.0300, -115.5000), // Sierra de San Pedro Mártir
            new GeoPoint(20.6114, -100.2861)  // Cerro El Cimatario
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_montana);

        etiqueta = findViewById(R.id.resultado);
        mapView = findViewById(R.id.map);

        mapView.setMultiTouchControls(true); // Habilitar gestos como zoom
        mapView.setTileSource(TileSourceFactory.MAPNIK);

        // Permisos de ubicación
        int permisoLocation = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION);
        if (permisoLocation == PackageManager.PERMISSION_DENIED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    }, 1);
        }

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                actualizarUbicacion(location);
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {}

            @Override
            public void onProviderEnabled(@NonNull String provider) {}

            @Override
            public void onProviderDisabled(@NonNull String provider) {}
        };

        // Botón para obtener la ubicación
        Button btnObtenerUbicacion = findViewById(R.id.btnObtenerUbicacion);
        btnObtenerUbicacion.setOnClickListener(view -> obtenerUbicacion());
    }

    private void obtenerUbicacion() {
        int permiso = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION);
        if (permiso == PackageManager.PERMISSION_GRANTED) {
            locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    10000,  // intervalo mínimo de tiempo entre actualizaciones en ms (10 segundos)
                    10,      // distancia mínima entre actualizaciones en metros
                    locationListener);
            Location lastKnownLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (lastKnownLocation != null) {
                actualizarUbicacion(lastKnownLocation);
            }

            Toast.makeText(this, "Buscando montañas cercanas...", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show();
        }
    }

    private void actualizarUbicacion(Location location) {
        double lat = location.getLatitude();
        double lon = location.getLongitude();
        etiqueta.setText("Ubicación: " + lat + ", " + lon);

        GeoPoint geoPoint = new GeoPoint(lat, lon);
        mapView.getController().setCenter(geoPoint);
        mapView.getController().setZoom(15);

        Marker marker = new Marker(mapView);
        marker.setPosition(geoPoint);
        marker.setTitle("Tú estás aquí");
        mapView.getOverlays().clear();
        mapView.getOverlays().add(marker);

        // Mostrar los marcadores de las montañas
        for (GeoPoint montana : montanas) {
            Marker marcador = new Marker(mapView);
            marcador.setPosition(montana);
            marcador.setTitle(getNombreMontana(montana));
            marcador.setIcon(getResources().getDrawable(R.drawable.ic_marker));

            // Añadir el listener de click
            marcador.setOnMarkerClickListener((marker1, mapView1) -> {
                // Abrir Google Maps para cada montaña
                Uri gmmIntentUri = Uri.parse("geo:" + montana.getLatitude() + "," + montana.getLongitude() + "?q=" + Uri.encode(getNombreMontana(montana)));
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                startActivity(mapIntent);
                return true; // Indica que el click ha sido manejado
            });

            mapView.getOverlays().add(marcador);
        }

        mapView.invalidate(); // Actualizar el mapa
        mostrarMensajeCercania(lat, lon);
    }

    private String getNombreMontana(GeoPoint punto) {
        // Nombres de las montañas
        if (punto.equals(montanas[0])) return "Nevado de Toluca";
        if (punto.equals(montanas[1])) return "Iztaccíhuatl";
        if (punto.equals(montanas[2])) return "Popocatépetl";
        if (punto.equals(montanas[3])) return "Malinche";
        if (punto.equals(montanas[4])) return "Pico de Orizaba";
        if (punto.equals(montanas[5])) return "Cerro de la Silla";
        if (punto.equals(montanas[6])) return "Sierra Madre Occidental";
        if (punto.equals(montanas[7])) return "Sierra Madre Oriental";
        if (punto.equals(montanas[8])) return "Volcán de Colima";
        if (punto.equals(montanas[9])) return "Nevado de Colima";
        if (punto.equals(montanas[10])) return "Cañón del Sumidero";
        if (punto.equals(montanas[11])) return "Sierra de San Pedro Mártir";
        if (punto.equals(montanas[12])) return "Cerro El Cimatario";
        return "Montaña";
    }

    private void mostrarMensajeCercania(double lat, double lon) {
        boolean cercaDeMontanas = false;

        for (GeoPoint montana : montanas) {
            float[] distanceResult = new float[1];
            Location.distanceBetween(lat, lon, montana.getLatitude(), montana.getLongitude(), distanceResult);
            float distanceInMeters = distanceResult[0];

            if (distanceInMeters < 50000) {
                cercaDeMontanas = true;
            }
        }

        if (cercaDeMontanas) {
            Toast.makeText(MontanaActivity.this, "¡Estás cerca de las montañas!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (locationManager != null && locationListener != null) {
            locationManager.removeUpdates(locationListener);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    10000,
                    10,
                    locationListener);
        }
    }

    public void ini(View view) {
        Intent obj = new Intent(this, activity_explorador.class);
        startActivity(obj);
        finish();
    }

    public void volver(View view) {
        finish();
    }
}
