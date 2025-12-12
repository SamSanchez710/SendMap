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

public class CaminataActivity extends AppCompatActivity {

    TextView etiqueta;
    MapView mapView;
    private LocationManager locationManager;
    private LocationListener locationListener;

    // Puntos para caminatas
    GeoPoint[] puntosInteres = {
            // Caminatas
            new GeoPoint(19.4326, -99.1332),  // Zócalo CDMX
            new GeoPoint(19.4236, -99.2292),  // Bosque de Chapultepec
            new GeoPoint(19.4350, -99.1411),  // Alameda Central
            new GeoPoint(19.3464, -99.1611),  // Coyoacán
            new GeoPoint(19.4196, -99.1895),  // Parque México
            new GeoPoint(19.4100, -99.1825),  // Parque España
            new GeoPoint(19.4025, -99.1578),  // Roma-Condesa
            new GeoPoint(19.4389, -99.1033),  // Centro Histórico
            new GeoPoint(19.4326, -99.1332),  // Paseo de la Reforma (same as Zócalo)
            new GeoPoint(25.6737, -100.3097), // Parque Fundidora, Monterrey
            new GeoPoint(22.1565, -100.9759), // Plaza Mayor SLP
            new GeoPoint(19.3326, -99.2819),  // Dinamos, CDMX
            new GeoPoint(19.1738, -96.1347),  // Malecón de Veracruz
            new GeoPoint(25.7034, -100.3150), // Parque Mexicano, Monterrey
            new GeoPoint(25.6750, -100.3181), // Corredor Cultural Regiomontano
            new GeoPoint(20.6597, -103.3496), // Centro Histórico GDL
            new GeoPoint(23.2495, -106.4125), // Malecón de Mazatlán
            new GeoPoint(25.6635, -100.3166), // Paseo Santa Lucía
            new GeoPoint(19.6925, -98.8438)   // Teotihuacán
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_caminata);

        etiqueta = findViewById(R.id.resultado);
        mapView = findViewById(R.id.map);

        mapView.setMultiTouchControls(true);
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
                    5000,
                    10,
                    locationListener);

            Location lastKnownLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (lastKnownLocation != null) {
                actualizarUbicacion(lastKnownLocation);
            }

            Toast.makeText(this, "Buscando rutas de caminata cercanas...", Toast.LENGTH_LONG).show();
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
        mapView.getController().setZoom(15); // Zoom más cercano para entorno urbano


        Marker marker = new Marker(mapView);
        marker.setPosition(geoPoint);
        marker.setTitle("Tú estás aquí");
        marker.setIcon(getResources().getDrawable(android.R.drawable.ic_menu_mylocation));
        mapView.getOverlays().clear();
        mapView.getOverlays().add(marker);


        for (GeoPoint punto : puntosInteres) {
            Marker marcador = new Marker(mapView);
            marcador.setPosition(punto);
            marcador.setTitle(getNombrePunto(punto));

            marcador.setIcon(getResources().getDrawable(R.drawable.caminata));

            marcador.setSnippet("Zona ideal para caminar");

            // Añadir el listener de click
            marcador.setOnMarkerClickListener((marker1, mapView1) -> {
                // Abrir Google Maps para cada punto de interés
                Uri gmmIntentUri = Uri.parse("geo:" + punto.getLatitude() + "," + punto.getLongitude() + "?q=" + Uri.encode(getNombrePunto(punto)));
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                startActivity(mapIntent);
                return true; // Indica que el click ha sido manejado
            });

            mapView.getOverlays().add(marcador);
        }

        mapView.invalidate();
        mostrarRecomendacionCaminata(lat, lon);
    }

    private String getNombrePunto(GeoPoint punto) {
        // Nombres
        if (punto.equals(puntosInteres[0])) return "Zócalo CDMX";
        if (punto.equals(puntosInteres[1])) return "Bosque Chapultepec";
        if (punto.equals(puntosInteres[2])) return "Alameda Central";
        if (punto.equals(puntosInteres[3])) return "Coyoacán";
        if (punto.equals(puntosInteres[4])) return "Parque México";
        if (punto.equals(puntosInteres[5])) return "Parque España";
        if (punto.equals(puntosInteres[6])) return "Roma-Condesa";
        if (punto.equals(puntosInteres[7])) return "Centro Histórico CDMX";
        if (punto.equals(puntosInteres[8])) return "Paseo de la Reforma";
        if (punto.equals(puntosInteres[9])) return "Parque Fundidora, Monterrey";
        if (punto.equals(puntosInteres[10])) return "Plaza Mayor SLP";
        if (punto.equals(puntosInteres[11])) return "Parque Nacional Dinamos";
        if (punto.equals(puntosInteres[12])) return "Malecón de Veracruz";
        if (punto.equals(puntosInteres[13])) return "Parque Mexicano, MTY";
        if (punto.equals(puntosInteres[14])) return "Corredor Cultural, MTY";
        if (punto.equals(puntosInteres[15])) return "Centro Histórico GDL";
        if (punto.equals(puntosInteres[16])) return "Malecón de Mazatlán";
        if (punto.equals(puntosInteres[17])) return "Paseo Santa Lucía, MTY";
        if (punto.equals(puntosInteres[18])) return "Zona Arqueológica Teotihuacán";

        return "Zona para caminar";
    }

    private void mostrarRecomendacionCaminata(double lat, double lon) {
        boolean cercaDePunto = false;
        String nombrePuntoCercano = "";
        float distanciaMasCercana = Float.MAX_VALUE;

        for (GeoPoint punto : puntosInteres) {
            float[] distanceResult = new float[1];
            Location.distanceBetween(lat, lon, punto.getLatitude(), punto.getLongitude(), distanceResult);
            float distanceInMeters = distanceResult[0];

            if (distanceInMeters < 2000) { // 2 km
                if (distanceInMeters < distanciaMasCercana) {
                    distanciaMasCercana = distanceInMeters;
                    nombrePuntoCercano = getNombrePunto(punto);
                    cercaDePunto = true;
                }
            }
        }

        if (cercaDePunto) {
            int distanciaMetros = (int)distanciaMasCercana;
            String mensaje;

            if (distanciaMetros < 500) {
                mensaje = "¡Estás en " + nombrePuntoCercano + "! Ideal para caminar";
            } else {
                mensaje = "Cerca de " + nombrePuntoCercano + " (" + distanciaMetros + " m) - Excelente para caminata";
            }

            Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (locationManager != null) {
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
                    5000,
                    10,
                    locationListener);
        }
    }

    public void volver(View view) {
        finish();
    }
}
