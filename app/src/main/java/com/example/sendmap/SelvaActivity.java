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

public class SelvaActivity extends AppCompatActivity {
    TextView etiqueta;
    MapView mapView;
    private LocationManager locationManager;
    private LocationListener locationListener;

    // Coordenadas de selvas y bosques
    GeoPoint[] areasNaturales = {
            new GeoPoint(18.6536, -95.0705),  // Selva de Los Tuxtlas, Veracruz
            new GeoPoint(16.1500, -92.1167),   // Selva Lacandona, Chiapas
            new GeoPoint(19.4236, -99.2292),   // Bosque de Chapultepec, CDMX
            new GeoPoint(19.3186, -99.1583),   // Bosque de Tlalpan
            new GeoPoint(20.6989, -103.4019),  // Bosque La Primavera, Jalisco
            new GeoPoint(25.5361, -100.2969),  // Parque Nacional Cumbres de Monterrey
            new GeoPoint(19.4236, -99.2292),   // Bosque de Chapultepec (already existed)
            new GeoPoint(19.3133, -88.5794),    // Selva Maya
            new GeoPoint(18.0889, -89.7792),    // Selva de Calakmul
            new GeoPoint(25.6740, -100.2619),   // Bosque de Monterrey (Sierra de las Mitras)
            new GeoPoint(30.0300, -115.5000),   // Sierra de San Pedro Mártir
            new GeoPoint(19.6560, -87.6943)     // Reserva de la Biosfera de Sian Ka'an
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_selva);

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
                    10000,  // 10 segundos
                    10,     // 10 metros
                    locationListener);

            Location lastKnownLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (lastKnownLocation != null) {
                actualizarUbicacion(lastKnownLocation);
            }

            Toast.makeText(this, "Buscando áreas naturales cercanas...", Toast.LENGTH_LONG).show();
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
        mapView.getController().setZoom(12);
        Marker marker = new Marker(mapView);
        marker.setPosition(geoPoint);
        marker.setTitle("Tú estás aquí");
        marker.setIcon(getResources().getDrawable(android.R.drawable.ic_menu_mylocation));
        mapView.getOverlays().clear();
        mapView.getOverlays().add(marker);

        // Marcadores
        for (GeoPoint area : areasNaturales) {
            Marker marcador = new Marker(mapView);
            marcador.setPosition(area);
            marcador.setTitle(getNombreArea(area));
            marcador.setIcon(getResources().getDrawable(R.drawable.arbol));

            // Añadir el listener de click
            marcador.setOnMarkerClickListener((marker1, mapView1) -> {
                // Abrir Google Maps para cada área natural
                Uri gmmIntentUri = Uri.parse("geo:" + area.getLatitude() + "," + area.getLongitude() + "?q=" + Uri.encode(getNombreArea(area)));
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                startActivity(mapIntent);
                return true; // Indica que el click ha sido manejado
            });

            mapView.getOverlays().add(marcador);
        }

        mapView.invalidate();
        mostrarMensajeCercania(lat, lon);
    }

    private String getNombreArea(GeoPoint punto) {
        // Nombres
        if (punto.equals(areasNaturales[0])) return "Selva de Los Tuxtlas";
        if (punto.equals(areasNaturales[1])) return "Selva Lacandona";
        if (punto.equals(areasNaturales[2])) return "Bosque de Chapultepec";
        if (punto.equals(areasNaturales[3])) return "Bosque de Tlalpan";
        if (punto.equals(areasNaturales[4])) return "Bosque La Primavera";
        if (punto.equals(areasNaturales[5])) return "Cumbres de Monterrey";
        if (punto.equals(areasNaturales[6])) return "Bosque de Chapultepec";
        if (punto.equals(areasNaturales[7])) return "Selva Maya";
        if (punto.equals(areasNaturales[8])) return "Selva de Calakmul";
        if (punto.equals(areasNaturales[9])) return "Bosque de Monterrey (Sierra de las Mitras)";
        if (punto.equals(areasNaturales[10])) return "Sierra de San Pedro Mártir";
        if (punto.equals(areasNaturales[11])) return "Reserva de Sian Ka'an";
        return "Área Natural Protegida";
    }

    private void mostrarMensajeCercania(double lat, double lon) {
        boolean cercaDeArea = false;
        String nombreAreaCercana = "";

        for (GeoPoint area : areasNaturales) {
            float[] distanceResult = new float[1];
            Location.distanceBetween(lat, lon, area.getLatitude(), area.getLongitude(), distanceResult);
            float distanceInMeters = distanceResult[0];

            if (distanceInMeters < 50000) { // 50 km
                cercaDeArea = true;
                nombreAreaCercana = getNombreArea(area);
                break;
            }
        }

        if (cercaDeArea) {
            Toast.makeText(this, "¡Estás cerca de " + nombreAreaCercana + "!", Toast.LENGTH_LONG).show();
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
                    10000,
                    10,
                    locationListener);
        }
    }

    public void volver(View view) {
        finish();
    }
}
