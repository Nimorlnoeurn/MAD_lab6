package com.example.myapplication.api;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ISO8601DateAdapter extends TypeAdapter<Date> {
    private final SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);

    @Override
    public void write(JsonWriter out, Date value) throws IOException {
        if (value == null) {
            out.nullValue();
            return;
        }
        out.value(isoFormat.format(value));
    }

    @Override
    public Date read(JsonReader in) throws IOException {
        try {
            String s = in.nextString();
            if (s == null) return null;
            return isoFormat.parse(s);
        } catch (ParseException e) {
            return null;
        }
    }
}