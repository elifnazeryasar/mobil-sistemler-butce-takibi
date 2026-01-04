package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.myapplication.R;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText etTutar;
    EditText etAciklama;
    RadioGroup rgTur;
    RadioButton rbGelir;
    RadioButton rbGider;
    Button btnKaydet;
    Button btnListele;
    TextView tvToplam;
    ListView listView;

    DBHelper dbHelper;
    ArrayList<String> liste;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etTutar = findViewById(R.id.etTutar);
        etAciklama = findViewById(R.id.etAciklama);
        rgTur = findViewById(R.id.rgTur);
        rbGelir = findViewById(R.id.rbGelir);
        rbGider = findViewById(R.id.rbGider);
        btnKaydet = findViewById(R.id.btnKaydet);
        btnListele = findViewById(R.id.btnListele);
        tvToplam = findViewById(R.id.tvToplam);
        listView = findViewById(R.id.listView);

        dbHelper = new DBHelper(this);
    }

    public void buClickKaydet(View view) {

        int tutar = Integer.parseInt(etTutar.getText().toString());
        String aciklama = etAciklama.getText().toString();
        String tur = rbGelir.isChecked() ? "Gelir" : "Gider";

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put("tutar", tutar);
        cv.put("aciklama", aciklama);
        cv.put("tur", tur);

        db.insert("harcamalar", null, cv);

        Toast.makeText(MainActivity.this,
                "Kayıt eklendi",
                Toast.LENGTH_SHORT).show();
    }

    public void buClickGoster(View view) {

        liste = new ArrayList<>();
        int toplam = 0;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM harcamalar", null);

        while (cursor.moveToNext()) {

            int tutar = cursor.getInt(1);
            String tur = cursor.getString(3);

            if (tur.equals("Gelir")) {
                toplam += tutar;
            } else {
                toplam -= tutar;
            }

            String satir =
                    tur + " - " +
                            tutar + " ₺ (" +
                            cursor.getString(2) + ")";
            liste.add(satir);
        }

        tvToplam.setText("Toplam Bakiye: " + toplam + " ₺");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                MainActivity.this,
                android.R.layout.simple_list_item_1,
                liste);

        listView.setAdapter(adapter);
    }
}