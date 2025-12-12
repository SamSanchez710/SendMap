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

public class PlayaActivity extends AppCompatActivity {

    TextView etiqueta;
    MapView mapView;
    private LocationManager locationManager;
    private LocationListener locationListener;

    // Coordenadas de playas y costas
    GeoPoint[] playas = {
            new GeoPoint(20.6296, -105.2307),  // Playa Los Muertos, Puerto Vallarta
            new GeoPoint(20.6784, -105.6507),  // Punta Mita
            new GeoPoint(16.8283, -99.9083),   // Playa La Ropa, Zihuatanejo
            new GeoPoint(17.6394, -101.5528),  // Playa Troncones
            new GeoPoint(21.0809, -86.7740),   // Playa Delfines, Cancún
            new GeoPoint(20.4224, -87.3237),   // Playa del Carmen
            new GeoPoint(18.5413, -87.7452),   // Mahahual
            new GeoPoint(19.0950, -104.4386),  // Playa La Audiencia, Manzanillo
            new GeoPoint(20.2113, -87.4653),   // Tulum, Quintana Roo
            new GeoPoint(15.8651, -97.1341),   // Playa Zicatela, Oaxaca
            new GeoPoint(31.8660, -116.5965),  // Costa de Baja California (Ensenada)
            new GeoPoint(20.6536, -105.2264),  // Bahía de Banderas (Jalisco/Nayarit)
            new GeoPoint(21.5235, -87.3134),   // Isla Holbox
            new GeoPoint(21.2420, -86.7312),   // Playa Norte, Isla Mujeres
            new GeoPoint(21.1581, -88.1236),   // Las Coloradas, Yucatán
            new GeoPoint(20.6122, -105.2399),  // Playa de los Muertos, Puerto Vallarta
            new GeoPoint(15.7640, -96.1700),   // Playa La Entrega, Huatulco
            new GeoPoint(24.2854, -110.3585),  // Playa Balandra, Baja California Sur
            new GeoPoint(20.7155, -105.5883),  // Playa del Amor (Islas Marietas)
            new GeoPoint(15.8651, -97.1341)    // Playa de Zicatela (duplicate of index 9)
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_playa);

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
                    10000,
                    10,
                    locationListener);

            Location lastKnownLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (lastKnownLocation != null) {
                actualizarUbicacion(lastKnownLocation);
            }

            Toast.makeText(this, "Buscando playas cercanas...", Toast.LENGTH_LONG).show();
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
        mapView.getController().setZoom(10); // Zoom más alejado para ver costas

        Marker marker = new Marker(mapView);
        marker.setPosition(geoPoint);
        marker.setTitle("Tú estás aquí");
        marker.setIcon(getResources().getDrawable(android.R.drawable.ic_menu_mylocation));
        mapView.getOverlays().clear();
        mapView.getOverlays().add(marker);

        // Mostrar los marcadores de las playas
        for (GeoPoint playa : playas) {
            Marker marcador = new Marker(mapView);
            marcador.setPosition(playa);
            marcador.setTitle(getNombrePlaya(playa));
            marcador.setIcon(getResources().getDrawable(R.drawable.playa));

            // Añadir el listener de click
            marcador.setOnMarkerClickListener((marker1, mapView1) -> {
                // Abrir Google Maps para cada playa
                Uri gmmIntentUri = Uri.parse("geo:" + playa.getLatitude() + "," + playa.getLongitude() + "?q=" + Uri.encode(getNombrePlaya(playa)));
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

    private String getNombrePlaya(GeoPoint punto) {
        // Nombres
        if (punto.equals(playas[0])) return "Playa Los Muertos, PV";
        if (punto.equals(playas[1])) return "Punta Mita";
        if (punto.equals(playas[2])) return "Playa La Ropa";
        if (punto.equals(playas[3])) return "Troncones";
        if (punto.equals(playas[4])) return "Playa Delfines";
        if (punto.equals(playas[5])) return "Playa del Carmen";
        if (punto.equals(playas[6])) return "Mahahual";
        if (punto.equals(playas[7])) return "Playa La Audiencia";
        if (punto.equals(playas[8])) return "Tulum";
        if (punto.equals(playas[9])) return "Playa Zicatela";
        if (punto.equals(playas[10])) return "Costa de Baja California";
        if (punto.equals(playas[11])) return "Bahía de Banderas";
        if (punto.equals(playas[12])) return "Isla Holbox";
        if (punto.equals(playas[13])) return "Playa Norte, Isla Mujeres";
        if (punto.equals(playas[14])) return "Las Coloradas";
        if (punto.equals(playas[15])) return "Playa de los Muertos (Vallarta)";
        if (punto.equals(playas[16])) return "Playa La Entrega";
        if (punto.equals(playas[17])) return "Playa Balandra";
        if (punto.equals(playas[18])) return "Playa del Amor (Marietas)";
        if (punto.equals(playas[19])) return "Playa de Zicatela";
        return "Playa";
    }

    private void mostrarMensajeCercania(double lat, double lon) {
        boolean cercaDePlaya = false;
        String nombrePlayaCercana = "";
        float distanciaMasCercana = Float.MAX_VALUE;

        for (GeoPoint playa : playas) {
            float[] distanceResult = new float[1];
            Location.distanceBetween(lat, lon, playa.getLatitude(), playa.getLongitude(), distanceResult);
            float distanceInMeters = distanceResult[0];

            if (distanceInMeters < 100000) {
                if (distanceInMeters < distanciaMasCercana) {
                    distanciaMasCercana = distanceInMeters;
                    nombrePlayaCercana = getNombrePlaya(playa);
                    cercaDePlaya = true;
                }
            }
        }

        if (cercaDePlaya) {
            int distanciaKm = (int)(distanciaMasCercana / 1000);
            Toast.makeText(this,
                    "¡Playa cercana! " + nombrePlayaCercana + " a " + distanciaKm + " km",
                    Toast.LENGTH_LONG).show();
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
