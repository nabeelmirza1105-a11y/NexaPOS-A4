package com.example.nexapos;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONObject;

public class ShopLocationActivity extends AppCompatActivity implements OnMapReadyCallback {
    private static final LatLng MAIN_SHOP = new LatLng(33.7104, 73.0563);

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_location);
        UiInsets.apply(this);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        boolean playOk = GoogleApiAvailability.getInstance()
                .isGooglePlayServicesAvailable(this) == ConnectionResult.SUCCESS;
        if (!playOk || !hasKey()) {
            Toast.makeText(this, R.string.map_error, Toast.LENGTH_LONG).show();
            return; // the app keeps running
        }
        SupportMapFragment map = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapContainer);
        if (map == null) {
            map = SupportMapFragment.newInstance();
            getSupportFragmentManager().beginTransaction().replace(R.id.mapContainer, map).commit();
        }
        map.getMapAsync(this);
    }

    private boolean hasKey() {
        try {
            ApplicationInfo info = getPackageManager()
                    .getApplicationInfo(getPackageName(), PackageManager.GET_META_DATA);
            String key = info.metaData.getString("com.google.android.geo.API_KEY");
            return key != null && !key.isEmpty();
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    @Override
    public void onMapReady(GoogleMap map) {
        String shop = AppSettings.prefs(this).getString("shop_name", "Nexa POS");
        map.addMarker(new MarkerOptions().position(MAIN_SHOP).title(shop));
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(MAIN_SHOP, 14f));
        map.getUiSettings().setZoomControlsEnabled(true);
        map.setOnMarkerClickListener(marker -> {
            Toast.makeText(this, marker.getTitle(), Toast.LENGTH_SHORT).show();
            return false; // also shows the name above the marker
        });
        ApiClient.get(this, "branches.php", body -> {
            try {
                JSONArray array = new JSONArray(body);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject o = array.getJSONObject(i);
                    map.addMarker(new MarkerOptions()
                            .position(new LatLng(o.getDouble("latitude"), o.getDouble("longitude")))
                            .title(o.getString("name")));
                }
            } catch (Exception e) {
                Log.d("NexaMap", "Bad branches reply", e);
            }
        });
    }
}
