package com.example.myapplication;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.ai.client.generativeai.type.GenerationConfig;

public class MainActivity extends AppCompatActivity {
    private TextView messageTextView;
    private TextView suggestionTextView;
    private Button newMessageButton;
    private GenerativeModel model;
    private static final String API_KEY = "TU_API_KEY_AQUI"; // Reemplaza con tu API key de Gemini

    private static final String PROMPT = "Eres un agente motivacional dentro de una aplicación Android. " +
            "Tu misión es inspirar al usuario con frases positivas, reflexiones creativas y sugerencias " +
            "que impulsen su bienestar emocional y mental. Adapta tus mensajes según la hora del día, " +
            "el estado de ánimo del usuario y sus intereses personales. Sé empático, cálido y estimulante. " +
            "Si el usuario se siente desanimado, responde con comprensión y energía positiva. " +
            "Si está motivado, refuerza su impulso con retos creativos o frases poderosas. " +
            "Evita respuestas técnicas; enfócate en inspiración, claridad y conexión emocional. " +
            "Genera una frase inspiradora y una sugerencia de actividad. Sepáralas con '|||'.";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Inicializar vistas
        messageTextView = findViewById(R.id.messageTextView);
        suggestionTextView = findViewById(R.id.suggestionTextView);
        newMessageButton = findViewById(R.id.newMessageButton);

        // Configurar Gemini
        GenerationConfig config = new GenerationConfig.Builder()
                .temperature(0.7f)
                .build();

        model = new GenerativeModel("gemini-pro", API_KEY, config);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Configurar el botón
        newMessageButton.setOnClickListener(v -> generateNewMessage());

        // Generar mensaje inicial
        generateNewMessage();
    }

    private void generateNewMessage() {
        model.generateContent(PROMPT)
                .addOnSuccessListener(response -> {
                    String[] parts = response.getText().split("\\|\\|\\|");
                    String message = parts[0].trim();
                    String suggestion = parts.length > 1 ? parts[1].trim() : "";

                    messageTextView.setText(message);
                    suggestionTextView.setText(suggestion);
                })
                .addOnFailureListener(e -> {
                    messageTextView.setText("No se pudo generar un mensaje nuevo");
                    suggestionTextView.setText("Por favor, intenta de nuevo más tarde");
                });
    }
}