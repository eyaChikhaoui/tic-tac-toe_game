package com.example.x_o;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
public class MainActivity extends AppCompatActivity {

    // Déclarations des variables
    private TextView playerOneName, playerTwoName, playerOneScore, playerTwoScore, playerTurn;
    private Button resetBtn, retrieveScoresBtn;
    
    // La liste des ImageView qui composent la grille
    private final List<ImageView> boxes = new ArrayList<>();
    
    // Tableau pour garder en mémoire l'état de chaque case (0=vide, 1=joueur1, 2=joueur2)
    private final int[] boxPositions = {0, 0, 0, 0, 0, 0, 0, 0, 0};
    
    // 1 = Tour du joueur 1, 2 = Tour du joueur 2
    private int playerTurnValue = 1;
    
    private int totalSelectedBoxes = 0;
    private int playerOneScoreValue = 0;  // Score du joueur X dans le tournoi
    private int playerTwoScoreValue = 0;  // Score du joueur O dans le tournoi
    private int drawCount = 0;  // Nombre de parties nulles
    
    // Variables de tournoi
    private int totalGames = 0;  // Nombre total de parties dans le tournoi
    private int currentGame = 0;  // Partie actuelle
    private boolean tournamentActive = false;
    private boolean gameInProgress = false;
    
    // Liste de toutes les combinaisons gagnantes
    private final List<int[]> combinationList = new ArrayList<>();
    
    private static final String SCORES_FILE = "tournament_scores.txt";

    // Noms des joueurs
    private String playerOneNameStr = "Joueur Un";
    private String playerTwoNameStr = "Joueur Deux";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Récupérer les noms des joueurs depuis l'Intent
        Intent intent = getIntent();
        if (intent != null) {
            playerOneNameStr = intent.getStringExtra("playerOneName");
            playerTwoNameStr = intent.getStringExtra("playerTwoName");
            if (playerOneNameStr == null || playerOneNameStr.isEmpty()) {
                playerOneNameStr = "Joueur Un";
            }
            if (playerTwoNameStr == null || playerTwoNameStr.isEmpty()) {
                playerTwoNameStr = "Joueur Deux";
            }
        }

        // Initialisation des vues
        playerOneName = findViewById(R.id.playerOneName);
        playerTwoName = findViewById(R.id.playerTwoName);
        playerOneScore = findViewById(R.id.playerOneScore);
        playerTwoScore = findViewById(R.id.playerTwoScore);
        playerTurn = findViewById(R.id.playerTurn);
        resetBtn = findViewById(R.id.resetBtn);
        retrieveScoresBtn = findViewById(R.id.retrieveScoresBtn);

        // Afficher les noms des joueurs
        playerOneName.setText(playerOneNameStr);
        playerTwoName.setText(playerTwoNameStr);

        // Initialisation de la grille
        boxes.add(findViewById(R.id.image1));
        boxes.add(findViewById(R.id.image2));
        boxes.add(findViewById(R.id.image3));
        boxes.add(findViewById(R.id.image4));
        boxes.add(findViewById(R.id.image5));
        boxes.add(findViewById(R.id.image6));
        boxes.add(findViewById(R.id.image7));
        boxes.add(findViewById(R.id.image8));
        boxes.add(findViewById(R.id.image9));

        // Définition des combinaisons gagnantes
        combinationList.add(new int[]{0, 1, 2});
        combinationList.add(new int[]{3, 4, 5});
        combinationList.add(new int[]{6, 7, 8});
        combinationList.add(new int[]{0, 3, 6});
        combinationList.add(new int[]{1, 4, 7});
        combinationList.add(new int[]{2, 5, 8});
        combinationList.add(new int[]{0, 4, 8});
        combinationList.add(new int[]{2, 4, 6});

        // Mise en place des écouteurs de clics
        for (int i = 0; i < boxes.size(); i++) {
            final int boxIndex = i;
            boxes.get(i).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!gameInProgress) return;
                    // Vérifier si la case est vide
                    if (boxPositions[boxIndex] == 0) {
                        totalSelectedBoxes++;

                        if (playerTurnValue == 1) {
                            boxes.get(boxIndex).setImageResource(R.drawable.ic_xicon);
                            boxPositions[boxIndex] = 1;
                            playerTurnValue = 2;
                            playerTurn.setText("Tour de " + playerTwoNameStr);
                        } else {
                            boxes.get(boxIndex).setImageResource(R.drawable.ic_oicon);
                            boxPositions[boxIndex] = 2;
                            playerTurnValue = 1;
                            playerTurn.setText("Tour de " + playerOneNameStr);
                        }

                        // Vérifier s'il y a un gagnant ou si c'est un match nul
                        checkWinner();
                    }
                }
            });
        }

        // Action du bouton Reset
        resetBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showStartTournamentDialog();
            }
        });

        // Action du bouton pour récupérer les scores
        retrieveScoresBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showRetrievedScores();
            }
        });

        // Afficher le dialogue de sélection du nombre de parties au démarrage
        showStartTournamentDialog();
    }

    private void showStartTournamentDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nouveau Tournoi");
        
        // Créer un NumberPicker
        final NumberPicker numberPicker = new NumberPicker(this);
        numberPicker.setMinValue(1);
        numberPicker.setMaxValue(10);
        numberPicker.setValue(3);
        numberPicker.setWrapSelectorWheel(false);
        
        builder.setView(numberPicker);
        
        builder.setPositiveButton("Commencer", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                totalGames = numberPicker.getValue();
                currentGame = 0;
                playerOneScoreValue = 0;
                playerTwoScoreValue = 0;
                drawCount = 0;
                tournamentActive = true;
                startNextGame();
            }
        });
        
        builder.setNegativeButton("Annuler", null);
        builder.setCancelable(false);
        builder.show();
    }

    private void startNextGame() {
        currentGame++;
        gameInProgress = true;
        restartMatch(false);
        playerTurn.setText("Partie " + currentGame + " / " + totalGames + " - Tour de " + playerOneNameStr);
        updateScores();
    }

    private void checkWinner() {
        boolean isWinner = false;
        // On parcourt chaque combinaison gagnante possible
        for (int[] combination : combinationList) {
            if (boxPositions[combination[0]] == boxPositions[combination[1]] &&
                    boxPositions[combination[1]] == boxPositions[combination[2]] &&
                    boxPositions[combination[0]] != 0) {

                isWinner = true;
                gameInProgress = false;
                // Le gagnant est celui qui a joué le dernier coup
                int winner = boxPositions[combination[0]];
                String winnerName = (winner == 1) ? playerOneNameStr + " (X)" : playerTwoNameStr + " (O)";

                // Mise à jour du score du tournoi
                if (winner == 1) {
                    playerOneScoreValue++;
                } else {
                    playerTwoScoreValue++;
                }
                updateScores();
                checkTournamentEnd(winnerName);
                break;
            }
        }
        // Si personne n'a gagné et que toutes les cases sont remplies
        if (!isWinner && totalSelectedBoxes == 9) {
            gameInProgress = false;
            drawCount++;
            updateScores();
            checkTournamentEnd("Match Nul");
        }
    }

    private void checkTournamentEnd(String gameResult) {
        if (currentGame >= totalGames) {
            // Le tournoi est terminé
            tournamentActive = false;
            saveScores();
            showTournamentWinner();
        } else {
            // Afficher le résultat de la partie et continuer
            showGameResultDialog(gameResult);
        }
    }

    private void showGameResultDialog(String result) {
            String message = "Résultat de la partie " + currentGame + " : " + result;
        new AlertDialog.Builder(this)
                .setTitle("Partie terminée")
                .setMessage(message + "\n\nScore actuel:\n" + playerOneNameStr + " (X): " + playerOneScoreValue + 
                           "\n" + playerTwoNameStr + " (O): " + playerTwoScoreValue + 
                           "\nMatchs nuls: " + drawCount)
                .setPositiveButton("Partie suivante", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        startNextGame();
                    }
                })
                .setCancelable(false)
                .show();
    }

    private void showTournamentWinner() {
        String winner;
        if (playerOneScoreValue > playerTwoScoreValue) {
            winner = playerOneNameStr + " (X)";
        } else if (playerTwoScoreValue > playerOneScoreValue) {
            winner = playerTwoNameStr + " (O)";
        } else {
            winner = "Égalité";
        }

        String message = "Tournoi terminé!\n\n" +
                "Score final:\n" +
                playerOneNameStr + " (X): " + playerOneScoreValue + "\n" +
                playerTwoNameStr + " (O): " + playerTwoScoreValue + "\n" +
                "Matchs nuls: " + drawCount + "\n" +
                "Total de parties: " + totalGames + "\n\n" +
                "Vainqueur: " + winner;

        new AlertDialog.Builder(this)
                .setTitle("Résultat du Tournoi")
                .setMessage(message)
                .setPositiveButton("Nouveau Tournoi", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        showStartTournamentDialog();
                    }
                })
                .setNegativeButton("Changer les joueurs", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent(MainActivity.this, AddPlayers.class);
                        startActivity(intent);
                        finish();
                    }
                })
                .setCancelable(false)
                .show();
    }

    private void updateScores() {
        playerOneScore.setText(String.valueOf(playerOneScoreValue));
        playerTwoScore.setText(String.valueOf(playerTwoScoreValue));
    }

    public void restartMatch(boolean resetScores) {
        // Remettre à zéro l'état des cases
        Arrays.fill(boxPositions, 0);

        // Réinitialiser les variables de jeu
        playerTurnValue = 1;
        totalSelectedBoxes = 0;
        if (tournamentActive) {
            playerTurn.setText("Partie " + currentGame + " / " + totalGames + " - Tour de " + playerOneNameStr);
        } else {
            playerTurn.setText("Tour de " + playerOneNameStr);
        }

        // Vider les images de la grille
        for (ImageView box : boxes) {
            box.setImageResource(R.drawable.transparent_box);
        }

        if (resetScores) {
            playerOneScoreValue = 0;
            playerTwoScoreValue = 0;
            drawCount = 0;
        }

        // Mettre à jour l'affichage des scores
        updateScores();
    }

    private void saveScores() {
        try {
            FileOutputStream fos = openFileOutput(SCORES_FILE, Context.MODE_PRIVATE);
            String data = playerOneScoreValue + "\n" + 
                         playerTwoScoreValue + "\n" + 
                         drawCount + "\n" + 
                         totalGames + "\n" + 
                         getTournamentWinner();
            fos.write(data.getBytes());
            fos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String getTournamentWinner() {
        if (playerOneScoreValue > playerTwoScoreValue) {
            return playerOneNameStr + " (X)";
        } else if (playerTwoScoreValue > playerOneScoreValue) {
            return playerTwoNameStr + " (O)";
        } else {
            return "Égalité";
        }
    }

    private void showRetrievedScores() {
        try {
            FileInputStream fis = openFileInput(SCORES_FILE);
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis));
            
            int xScore = Integer.parseInt(reader.readLine());
            int oScore = Integer.parseInt(reader.readLine());
            int draws = Integer.parseInt(reader.readLine());
            int total = Integer.parseInt(reader.readLine());
            String winner = reader.readLine();
            
            reader.close();
            fis.close();

            String message = "Scores du dernier tournoi:\n\n" +
                    "Score " + playerOneNameStr + " (X): " + xScore + "\n" +
                    "Score " + playerTwoNameStr + " (O): " + oScore + "\n" +
                    "Nombre de parties nulles: " + draws + "\n" +
                    "Nombre total de parties: " + total + "\n" +
                    "Vainqueur: " + winner;

            new AlertDialog.Builder(this)
                    .setTitle("Scores du dernier tournoi")
                    .setMessage(message)
                    .setPositiveButton("OK", null)
                    .show();
        } catch (IOException e) {
            Toast.makeText(this, "Aucun score enregistré", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors de la lecture des scores", Toast.LENGTH_SHORT).show();
        }
    }
}
