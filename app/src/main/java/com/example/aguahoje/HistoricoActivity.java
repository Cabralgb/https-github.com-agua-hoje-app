package com.example.aguahoje;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class HistoricoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historico);

        TextView tv = findViewById(R.id.tvHistorico);
        SharedPreferences prefs = getSharedPreferences("agua", MODE_PRIVATE);

        String detal = prefs.getString("historico_detalhado", "[]");
        String resumo = prefs.getString("historico_resumo", "[]");

        StringBuilder sb = new StringBuilder();

        sb.append("-- Resumos diários --\n");
        try {
            JSONArray arr = new JSONArray(resumo);
            if (arr.length() == 0) sb.append("Sem resumos salvos\n");
            for (int i = 0; i < arr.length(); i++){
                JSONObject o = arr.getJSONObject(i);
                sb.append(o.getString("date")).append(" : ").append(o.getInt("total_ml")).append("ml\n");
            }
        } catch (JSONException e){ sb.append("Erro ao ler resumos\n"); }

        sb.append("\n-- Registros detalhados (horário) --\n");
        try {
            JSONArray arr2 = new JSONArray(detal);
            if (arr2.length() == 0) sb.append("Sem registros detalhados\n");
            for (int i = 0; i < arr2.length(); i++){
                JSONObject o = arr2.getJSONObject(i);
                sb.append(o.getString("time")).append(" : +").append(o.getInt("ml")).append("ml\n");
            }
        } catch (JSONException e){ sb.append("Erro ao ler registros\n"); }

        tv.setText(sb.toString());
    }
}
