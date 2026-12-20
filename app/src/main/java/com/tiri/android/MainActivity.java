package com.tiri.android;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import android.view.Gravity;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView text = new TextView(this);
        text.setText("أقوى الزخارف");
        text.setTextSize(30);
        text.setGravity(Gravity.CENTER);
        text.setTextDirection(TextView.TEXT_DIRECTION_RTL);

        setContentView(text);
    }
}
