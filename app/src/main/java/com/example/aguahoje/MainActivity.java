package com.example.aguahoje;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    int atual = 0;
    final int meta = 2000;
    SharedPreferences prefs;

    TextView txtAtual;
    ProgressBar progresso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences("agua", MODE_PRIVATE);
        atual = prefs.getInt("consumo", 0);

        txtAtual = findViewById(R.id.txtAtual);
        progresso = findViewById(R.id.progresso);

        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnReset = findViewById(R.id.btnReset);
        Button btnHistorico = findViewById(R.id.btnHistorico);

        atualizarUI();

        btnAdd.setOnClickListener(v -> {
            atual += 250;
            if (atual < 0) atual = 0;
            prefs.edit().putInt("consumo", atual).apply();

            // salva registro detalhado com horário
            salvarRegistro(250);
            atualizarUI();
        });

        btnReset.setOnClickListener(v -> {
            if (atual == 0) return;
            // confirma ação e salva resumo do dia
            new AlertDialog.Builder(this)
                    .setTitle("Resetar dia")
                    .setMessage("Deseja salvar o dia e zerar o consumo?")
                    .setPositiveButton("Sim", (dialog, which) -> {
                        // guarda resumo (total) em histórico resumo
                        salvarResumoDiario(atual);
                        atual = 0;
                        prefs.edit().putInt("consumo", atual).apply();
                        atualizarUI();
                    })
                    .setNegativeButton("Não", null)
                    .show();
        });

        btnHistorico.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoricoActivity.class))
        );
    }

    void atualizarUI(){
        txtAtual.setText(getString(R.string.consumido, atual));
        progresso.setMax(meta);
        progresso.setProgress(Math.min(atual, meta));
    }

    void salvarRegistro(int ml){
        try {
            String hist = prefs.getString("historico_detalhado", "[]");
            JSONArray arr = new JSONArray(hist);
            JSONObject obj = new JSONObject();
            String horario = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
            obj.put("time", horario);
            obj.put("ml", ml);
            arr.put(obj);
            prefs.edit().putString("historico_detalhado", arr.toString()).apply();
        } catch (JSONException e){ e.printStackTrace(); }
    }

    void salvarResumoDiario(int total){
        try {
            String resumo = prefs.getString("historico_resumo", "[]");
            JSONArray arr = new JSONArray(resumo);
            JSONObject obj = new JSONObject();
            String data = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            obj.put("date", data);
            obj.put("total_ml", total);
            arr.put(obj);
            prefs.edit().putString("historico_resumo", arr.toString()).apply();
        } catch (JSONException e){ e.printStackTrace(); }
    }
}
