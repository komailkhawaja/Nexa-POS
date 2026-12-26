package com.example.nexapos;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Toast;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ShopLocationActivity extends AppCompatActivity {
    // Main shop position: change these to your own shop.
    private static final LatLng MAIN_SHOP = new LatLng(33.7104, 73.0565);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_location);
        getWindow().setStatusBarColor(getColor(R.color.nexa_forest_dark));
        ((TextView) findViewById(R.id.tvPlaceholderTitle)).setText(R.string.shop_location_title);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        SupportMapFragment fragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        boolean playServices = GoogleApiAvailability.getInstance()
                .isGooglePlayServicesAvailable(this) == ConnectionResult.SUCCESS;
        if (fragment == null || !playServices
                || getString(R.string.google_maps_key).startsWith("PASTE")) {
            Toast.makeText(this, "Map cannot be shown", Toast.LENGTH_LONG).show();
            return;
        }
        fragment.getMapAsync(this::showMarkers);
    }

    private void showMarkers(GoogleMap map) {
        map.addMarker(new MarkerOptions().position(MAIN_SHOP).title(AppSettings.shopName(this)));
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(MAIN_SHOP, 14));
        ApiClient api = new ApiClient(this);
        api.get("branches.php", body -> {
            if (isFinishing() || isDestroyed()) return;
            try {
                JSONArray branches = new JSONArray(body);
                for (int i = 0; i < branches.length(); i++) {
                    JSONObject b = branches.getJSONObject(i);
                    map.addMarker(new MarkerOptions()
                            .position(new LatLng(b.getDouble("latitude"), b.getDouble("longitude")))
                            .title(b.getString("name")));
                }
            } catch (JSONException e) {
                api.showBadResponse();
            }
        });
    }
}
