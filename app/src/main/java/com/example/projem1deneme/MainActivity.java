package com.example.projem1deneme;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.ChecksSdkIntAtLeast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;


import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    TextView txtBaslik, txtListe;
    EditText edtIsim, edtYemek, edtFiyat, edtBahsis;
    Button btnKisiEkle, btnIleri,btnEkranGecmis, btnTarihAra,btnGeri1, btnYmkEkle, btnIleri2,
            btnHesapla, btnGeri3, btnKaydet, btnIleri3, btnSifirla, btnGeri4, btnYeniHesap;
    LinearLayout adim1, adim2, adim3, adim4, layoutYemekler, layoutSonuc, layoutHesaplar;
    CheckBox cbKisiBasi;

    ArrayList<String> kisiler = new ArrayList<>();
    ArrayList<Yemek> yemekler = new ArrayList<>();
    static class Yemek {
        String ad;
        double fiyat;
        ArrayList<String> yiyenler = new ArrayList<>();

        boolean kisiBasi;
    }

    SharedPreferences sh;
    String sonucMetni = "";
    boolean kaydedildi = false; // aynı fişi geçmişe iki kez kaydetmemek için
    static final String EVREN_KEY = "";
    EvrenApi evrenApi;
    Button btnMesaj;
    TextView txtMesaj;
    static final String AYIRAC = "\n--------------\n";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

         sh = getSharedPreferences("hesaplar", MODE_PRIVATE);

         txtListe = findViewById(R.id.txtIsimListe);
         edtIsim = findViewById(R.id.edtKim);
         btnKisiEkle = findViewById(R.id.btnEkle);
         btnIleri = findViewById(R.id.btnIleri);
         btnEkranGecmis = findViewById(R.id.btnGecmisAnaEkran);
        btnTarihAra = findViewById(R.id.btnTarihAra);
         btnGeri1 = findViewById(R.id.btnGeri1);
         btnIleri2 = findViewById(R.id.btnIleri2);
         btnYmkEkle = findViewById(R.id.btnYemekEkle);
         edtYemek = findViewById(R.id.edtYemek);
         edtFiyat = findViewById(R.id.edtFiyat);
         layoutYemekler = findViewById(R.id.layoutYemekler);
         edtBahsis = findViewById(R.id.edtBahsis);
         btnHesapla = findViewById(R.id.btnHesapla);
         btnGeri3 = findViewById(R.id.btnGeri3);
         btnKaydet = findViewById(R.id.btnKaydet);
         btnIleri3 = findViewById(R.id.btnIleri3);
         layoutSonuc = findViewById(R.id.layoutSonuc);
         layoutHesaplar = findViewById(R.id.layoutHesaplar);
         btnSifirla = findViewById(R.id.btnSifirla);
         btnGeri4 = findViewById(R.id.btnGeri4);
         btnYeniHesap = findViewById(R.id.btnYeniHesap);
         adim1 = findViewById(R.id.adim1);
         adim2 = findViewById(R.id.adim2);
         adim3 = findViewById(R.id.adim3);
         adim4 = findViewById(R.id.adim4);
         cbKisiBasi = findViewById(R.id.chkKisiBasi);
        btnMesaj = findViewById(R.id.btnMesaj);
        txtMesaj = findViewById(R.id.txtMesaj);

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://evren-llmapi.ssyz.org.tr/v1/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        evrenApi = retrofit.create(EvrenApi.class);

        btnMesaj.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mesajIste();
            }
        });


        btnKisiEkle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               kisiEkle();
            }
        });

        btnIleri.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (kisiler.size() < 2) {
                    Toast.makeText(MainActivity.this, "Lütfen en az 2 isim giriniz!", Toast.LENGTH_SHORT).show();
                } else {
                    adimGoster(2);
                }
            }
        });

        btnEkranGecmis.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                adimGoster(4);
                gecmisGoster();            // sadece bu
            }
        });

        btnTarihAra.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar c = Calendar.getInstance();
                new DatePickerDialog(MainActivity.this, (view, yil, ay, gun) -> {
                    String tarih = String.format(Locale.getDefault(), "%02d.%02d.%d", gun, ay + 1, yil);
                    adimGoster(4);
                    gecmisGoster(tarih);
                }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
            }
        });

        btnGeri1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                adimGoster(1);
            }
        });

        btnYmkEkle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                yemekEkle();
            }
        });

        btnIleri2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (yemekler.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Önce en az bir yemek ekle", Toast.LENGTH_SHORT).show();
                } else {
                    adimGoster(3);
                }
            }
        });

        btnGeri3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                adimGoster(2);
            }
        });

        btnHesapla.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hesapla();
            }
        });

        btnGeri4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                adimGoster(3);
                btnHesapla.setEnabled(false);
            }
        });

        btnKaydet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                kaydet();
            }
        });

        btnIleri3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                adimGoster(4);
                gecmisGoster();
            }
        });

        btnSifirla.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sh.edit().remove("gecmis").apply();
                kisiler.clear();
                yemekler.clear();
                sonucMetni = "";
                kaydedildi = false;

                txtMesaj.setText("");
                txtListe.setText("");
                layoutYemekler.removeAllViews();
                layoutSonuc.removeAllViews();
                edtBahsis.setText("");

                adimGoster(1);
            }
        });

        btnYeniHesap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                kisiler.clear();
                yemekler.clear();
                sonucMetni = "";
                kaydedildi = false;

                txtMesaj.setText("");
                txtListe.setText("");
                layoutYemekler.removeAllViews();
                layoutSonuc.removeAllViews();
                edtBahsis.setText("");
                btnHesapla.setEnabled(true);

                adimGoster(1);
            }
        });

    }

    private void mesajIste() {
        if (sonucMetni.isEmpty()) {
            Toast.makeText(this, "Önce hesapla", Toast.LENGTH_SHORT).show();
            return;
        }

        EvrenRequest istek = new EvrenRequest();
        istek.model = "auto";
        istek.max_tokens = 500;
        istek.messages = new ArrayList<>();
        istek.messages.add(new EvrenRequest.Message("user",
                "Arkadaş grubuna atılacak, en fazla 4 cümlelik samimi bir Türkçe hesap hatırlatma mesajı yaz. "
                        + "- Türkçe yaz, sokak ağzına kaçmadan günlük, samimi dil kullan.\n"
                        + "- Düz metin yaz. Markdown, yıldız, tire, emoji kullanma.\n"
                        + "- Her kişinin adını ve ödeyeceği tutarı mutlaka yaz.\n"
                        + "- Yemeklerden en fazla bir cümlede kısaca bahset.\n"
                        + "- " + (evrenBahsisYazi.isEmpty() || evrenBahsisYazi.equals("0")
                        ? "Bahşiş yok, bahşişten bahsetme.\n"
                        : "Tutarlara %" + evrenBahsisYazi + " bahşiş dahil, bunu bir cümlede belirt.\n")
                        + "-Yalnızca aşağıdaki bilgileri kullan, başka bilgi uydurma. Hesap: " + sonucMetni));

        txtMesaj.setText("EVREN Yazıyor..");
        btnMesaj.setEnabled(false);

        evrenApi.sor(EVREN_KEY, istek).enqueue(new Callback<EvrenResponse>() {
            @Override
            public void onResponse(Call<EvrenResponse> call, Response<EvrenResponse> response) {
                btnMesaj.setEnabled(true);
                if (response.isSuccessful()) {
                    EvrenResponse r = response.body();
                    if (r != null && r.choices != null && !r.choices.isEmpty()
                            && r.choices.get(0).message != null
                            && r.choices.get(0).message.content != null) {
                        txtMesaj.setText(r.choices.get(0).message.content);
                    } else {
                        txtMesaj.setText("Cevap boş geldi");
                    }
                } else {
                    txtMesaj.setText("Hata kodu: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<EvrenResponse> call, Throwable t) {
                btnMesaj.setEnabled(true);
                txtMesaj.setText("Bağlantı hatası: " + t.getMessage());
            }
        });
    }

    private void kaydet(){

        if (sonucMetni.isEmpty()){
            Toast.makeText(MainActivity.this, "Hesaplama yapılmamış!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (kaydedildi) {
            Toast.makeText(MainActivity.this, "Bu hesap daha önce kaydedildi!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Bugünün tarihi: gün.ay.yıl
        String tarih = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date());
        String kayit = tarih + "\n" + sonucMetni;

        String eski = sh.getString("gecmis", "");
        String yeni;

        if (eski.isEmpty()) {
            yeni = kayit;
        } else {
            yeni = kayit + AYIRAC + eski;
        }

        sh.edit().putString("gecmis", yeni).apply();
        kaydedildi = true;
        Toast.makeText(MainActivity.this, "Kaydedildi", Toast.LENGTH_SHORT).show();

    }

    private void gecmisGoster(){
        gecmisGoster(null);   // filtre yok, hepsini göster
    }

    private void gecmisGoster(String filtre){
        layoutHesaplar.removeAllViews();
        String tumHesap = sh.getString("gecmis", "");

        if (tumHesap.isEmpty()){
            TextView bos = new TextView(this);
            bos.setText("Kayıtlı hesap geçmişi yok.");
            layoutHesaplar.addView(bos);
            return;
        }
        String[] kayitlar = tumHesap.split(AYIRAC);
        int bulunan = 0;

        for (int i = 0; i < kayitlar.length; i++) {
            String kayit = kayitlar[i];

            // filtre varsa ve kayıt o tarihle başlamıyorsa atla
            if (filtre != null && !kayit.startsWith(filtre)) {
                continue;
            }
            bulunan++;

            TextView tv = new TextView(this);
            tv.setText(kayit);

            tv.setTextSize(15);
            tv.setTextColor(0xFF3D2530);
            tv.setBackgroundResource(R.drawable.bg_item);
            tv.setPadding(14, 12, 14, 12);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = 10;
            layoutHesaplar.addView(tv, lp);
        }

        if (bulunan == 0) {
            TextView yok = new TextView(this);
            yok.setText("Bu tarihte kayıtlı hesap yok.");
            layoutHesaplar.addView(yok);
        }
    }
    private void kisiEkle(){
        String isim = edtIsim.getText().toString().trim();
        if (isim.isEmpty()) {
            Toast.makeText(this, "İsim yazmalısın", Toast.LENGTH_SHORT).show();
            return;
        }

        kisiler.add(isim);

        txtListe.append("• " + isim + "\n");
        edtIsim.setText("");

    }

    private void yemekEkle(){

        String yemek = edtYemek.getText().toString().trim();
        String yemekFiyat = edtFiyat.getText().toString().trim();

        if (yemek.isEmpty()){
            Toast.makeText(this, "Yemek ismi girmelisin", Toast.LENGTH_SHORT).show();
            return;
        }

        double fiyat;
        try {
            fiyat = Double.parseDouble(yemekFiyat);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Geçerli bir fiyat yaz", Toast.LENGTH_SHORT).show();
            return;
        }

        Yemek ymk = new Yemek();
        ymk.ad = yemek;
        ymk.fiyat = fiyat;
        ymk.yiyenler.addAll(kisiler);
        yemekler.add(ymk);
        ymk.kisiBasi = cbKisiBasi.isChecked();

        TextView baslik = new TextView(this);
        baslik.setText(ymk.ad + " - " + ymk.fiyat + " ₺");
        baslik.setTextSize(22);
        layoutYemekler.addView(baslik);
        baslik.setText(ymk.ad + " - " + String.format("%.2f", ymk.fiyat) + " ₺");
        baslik.setTextSize(18);
        baslik.setTextColor(0xFF3D2530);
        baslik.setTypeface(null, android.graphics.Typeface.BOLD);
        baslik.setPadding(0, 12, 0, 0);

        for (String isim : kisiler) {
            CheckBox cb = new CheckBox(this);
            cb.setText(isim);
            cb.setChecked(true);
            cb.setButtonTintList(android.content.res.ColorStateList.valueOf(0xFFD14D7A));
            layoutYemekler.addView(cb);

            cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener(){
                @Override
                public void onCheckedChanged(@NonNull CompoundButton buttonView, boolean isChecked) {
                    if (isChecked) {
                        if (!ymk.yiyenler.contains(isim)) {
                            ymk.yiyenler.add(isim);
                        }
                    } else {
                        ymk.yiyenler.remove(isim);
                    }
                }

            });

        }

        edtYemek.setText("");
        edtFiyat.setText("");
        cbKisiBasi.setChecked(false);

    }

    String evrenBahsisYazi = ""; //EVREN için bahşişi tut

    private void hesapla(){
        String metin = "";

        // Bahşiş yüzdesini al
        String bahsisYazi = edtBahsis.getText().toString().trim();
        evrenBahsisYazi = bahsisYazi;
        double bahsis = 0;
        if (!bahsisYazi.isEmpty()) {
            bahsis = Double.parseDouble(bahsisYazi);
        }

        layoutSonuc.removeAllViews();
        double genelToplam = 0;

        // her kişi için ayrı hesap yap
        for (int i = 0; i < kisiler.size(); i++) {

            String isim = kisiler.get(i);
            double yemekToplam = 0;
            String detay = "";

            // kişinin yediği yemekleri bul
            for (int j = 0; j < yemekler.size(); j++) {
                Yemek ymk = yemekler.get(j);

                if (ymk.yiyenler.contains(isim)) {
                    double pay;

                    if (ymk.kisiBasi) {
                        pay = ymk.fiyat;                          // kişi başı işaretliyse herkese yemeğini fiyatı eklenir
                    } else {
                        pay = ymk.fiyat / ymk.yiyenler.size();    // işaretli değilse bölünür
                    }

                    yemekToplam = yemekToplam + pay;
                    detay = detay + "- " + ymk.ad + ": " + String.format("%.2f", pay) + " ₺\n";
                }
            }

            // Bahşişi ekleme
            double bahsisTutar = yemekToplam * bahsis / 100;
            double odenecek = yemekToplam + bahsisTutar;
            genelToplam = genelToplam + odenecek;

            // üstte kişi ve toplamı
            String satir = isim + ": " + String.format("%.2f", odenecek) + " ₺";
            TextView txt = new TextView(this);
            txt.setText(satir);
            txt.setTextSize(18);
            txt.setTypeface(null, android.graphics.Typeface.BOLD);
            layoutSonuc.addView(txt);

            // alt satırda detaylı yemek
            TextView txtDetay = new TextView(this);
            txtDetay.setText(detay.trim());
            txtDetay.setTextSize(13);
            txtDetay.setPadding(24, 0, 0, 16);
            layoutSonuc.addView(txtDetay);

            // Kaydet butonuyla yazı kaydedilir
            metin = metin + satir + "\n" + detay;
        }

        // Genel toplam
        String genelYazi = "Genel toplam: " + String.format("%.2f", genelToplam) + " ₺";
        TextView genel = new TextView(this);
        genel.setText(genelYazi);
        genel.setTextSize(18);
        layoutSonuc.addView(genel);

        metin = metin + genelYazi;
        sonucMetni = metin;

    }
    private void adimGoster(int no) {
        if (no == 1) {
            adim1.setVisibility(View.VISIBLE);

        } else {
            adim1.setVisibility(View.GONE);
        }

        if (no == 2) {
            adim2.setVisibility(View.VISIBLE);
        } else {
            adim2.setVisibility(View.GONE);
        }

        if (no == 3) {
            adim3.setVisibility(View.VISIBLE);
        } else {
            adim3.setVisibility(View.GONE);
        }

        if (no == 4) {
            adim4.setVisibility(View.VISIBLE);
        } else {
            adim4.setVisibility(View.GONE);
        }
    }
}