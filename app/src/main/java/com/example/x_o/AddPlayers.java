package com.example.x_o;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class AddPlayers extends AppCompatActivity {

    private EditText playerOneEditText, playerTwoEditText;
    private Button startGameButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_players);

        playerOneEditText = findViewById(R.id.playerOne);
        playerTwoEditText = findViewById(R.id.playerTwo);
        startGameButton = findViewById(R.id.startGameButton);

        startGameButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String playerOneName = playerOneEditText.getText().toString().trim();
                String playerTwoName = playerTwoEditText.getText().toString().trim();

                // Vérifier que les noms ne sont pas vides
                if (playerOneName.isEmpty()) {
                    playerOneName = "Player One";
                }
                if (playerTwoName.isEmpty()) {
                    playerTwoName = "Player Two";
                }

                // Vérifier que les noms sont différents
                if (playerOneName.equals(playerTwoName)) {
                    Toast.makeText(AddPlayers.this, "Les noms des joueurs doivent être différents", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Passer les noms à MainActivity
                Intent intent = new Intent(AddPlayers.this, MainActivity.class);
                intent.putExtra("playerOneName", playerOneName);
                intent.putExtra("playerTwoName", playerTwoName);
                startActivity(intent);
                finish(); // Fermer cette activité
            }
        });
    }
}

