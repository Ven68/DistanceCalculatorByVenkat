package com.venkat.distancecalculator;

import android.Manifest;
import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.provider.Settings;
import android.view.View;
import android.widget.*;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    EditText destination;
    TextView status, result;
    Location current, target;
    String resolvedName;
    int blue = Color.rgb(25, 91, 201);
    int dp(float n) { return (int)(n*getResources().getDisplayMetrics().density+0.5f); }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout outer=new LinearLayout(this); outer.setOrientation(LinearLayout.VERTICAL); outer.setBackgroundColor(Color.rgb(246,248,252));
        ScrollView scroll=new ScrollView(this); outer.addView(scroll);
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(20),dp(24),dp(20),dp(24));scroll.addView(box);
        TextView title=new TextView(this);title.setText("Distance Calculator\nby Venkat");title.setTextColor(blue);title.setTextSize(27);title.setTypeface(null,Typeface.BOLD);box.addView(title);
        label(box,"FROM");status=new TextView(this);status.setText("Detecting current location...");status.setTextSize(17);box.addView(status);
        button(box,"Refresh GPS location",()->getLocation());
        label(box,"TO (PLACE OR ADDRESS)");destination=new EditText(this);destination.setSingleLine(true);destination.setHint("e.g. Marina Beach, Chennai");destination.setTextSize(17);box.addView(destination);
        button(box,"Calculate distance",()->calculate());
        result=new TextView(this);result.setText("Enter a destination, then tap Calculate distance.\n\nDistance shown here is straight-line distance, not road distance.");result.setTextSize(18);result.setPadding(0,dp(20),0,dp(16));box.addView(result);
        label(box,"DIRECTIONS IN GOOGLE MAPS");
        button(box,"🚗  Car directions",()->directions("driving"));
        button(box,"🚌  Bus directions",()->directions("transit"));
        button(box,"🚶  Walking directions",()->directions("walking"));
        TextView foot=new TextView(this);foot.setText("Directions open in Google Maps. Bus availability depends on the area. No paid API key required.");foot.setTextColor(Color.DKGRAY);foot.setPadding(0,dp(18),0,0);box.addView(foot);
        setContentView(outer);getLocation();
    }
    void label(LinearLayout b,String s){TextView t=new TextView(this);t.setText(s);t.setTextColor(blue);t.setTypeface(null,Typeface.BOLD);t.setPadding(0,dp(24),0,dp(8));b.addView(t);}
    void button(LinearLayout b,String s,Runnable action){Button x=new Button(this);x.setText(s);x.setAllCaps(false);x.setTextSize(16);x.setOnClickListener(v->action.run());b.addView(x);}
    void getLocation(){
        if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED && checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)!=PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION},1);return;
        }
        LocationManager lm=(LocationManager)getSystemService(LOCATION_SERVICE);
        Location best=null;
        for(String provider:lm.getProviders(true)){
            try{Location l=lm.getLastKnownLocation(provider);if(l!=null && (best==null || l.getTime()>best.getTime()))best=l;}catch(SecurityException ignored){}
        }
        if(best!=null){current=best;status.setText(String.format(Locale.US,"Current GPS: %.5f, %.5f",current.getLatitude(),current.getLongitude()));}
        else status.setText("Waiting for GPS. Turn on Location and tap Refresh GPS location.");
        try{
            if(lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) lm.requestSingleUpdate(LocationManager.GPS_PROVIDER,l->{current=l;status.setText(String.format(Locale.US,"Current GPS: %.5f, %.5f",l.getLatitude(),l.getLongitude()));},Looper.getMainLooper());
            if(lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) lm.requestSingleUpdate(LocationManager.NETWORK_PROVIDER,l->{if(current==null || l.getAccuracy()<current.getAccuracy()){current=l;status.setText(String.format(Locale.US,"Current GPS: %.5f, %.5f",l.getLatitude(),l.getLongitude()));}},Looper.getMainLooper());
        }catch(Exception ignored){}
    }
    @Override public void onRequestPermissionsResult(int code,String[] p,int[] grants){super.onRequestPermissionsResult(code,p,grants);if(code==1){boolean ok=false;for(int g:grants)if(g==PackageManager.PERMISSION_GRANTED)ok=true;if(ok)getLocation();else status.setText("Location permission denied. Enable it in Android Settings.");}}
    void calculate(){
        String q=destination.getText().toString().trim();if(q.isEmpty()){result.setText("Please enter a destination.");return;}
        if(current==null){result.setText("Current location unavailable. Enable Location and tap Refresh GPS location.");getLocation();return;}
        result.setText("Finding destination...");target=null;resolvedName=null;
        new Thread(()->{
            try{
                Geocoder geo=new Geocoder(this,Locale.getDefault());List<Address> a=geo.getFromLocationName(q,1);
                if(a==null || a.isEmpty())throw new Exception("Place not found");
                Address addr=a.get(0);Location loc=new Location("destination");loc.setLatitude(addr.getLatitude());loc.setLongitude(addr.getLongitude());
                double km=current.distanceTo(loc)/1000.0;
                runOnUiThread(()->{target=loc;resolvedName=q;result.setText(String.format(Locale.US,"Straight-line distance: %.2f km\n\nRoad distance and travel time are shown in Google Maps.",km));});
            }catch(Exception e){runOnUiThread(()->result.setText("Couldn't locate this place using the phone's free geocoder. Try a fuller address. You can still open directions below."));}
        }).start();
    }
    void directions(String mode){
        String q=destination.getText().toString().trim();if(q.isEmpty()){result.setText("Enter a destination first.");return;}
        String origin=current==null?"":String.format(Locale.US,"%.6f,%.6f",current.getLatitude(),current.getLongitude());
        Uri uri=new Uri.Builder().scheme("https").authority("www.google.com").path("/maps/dir/").appendQueryParameter("api","1").appendQueryParameter("destination",q).appendQueryParameter("travelmode",mode).build();
        if(!origin.isEmpty())uri=uri.buildUpon().appendQueryParameter("origin",origin).build();
        try{startActivity(new Intent(Intent.ACTION_VIEW,uri));}catch(Exception e){result.setText("No app or browser available to open Google Maps.");}
    }
}
