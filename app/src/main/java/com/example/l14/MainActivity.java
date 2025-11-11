package com.example.l14;

import androidx.appcompat.app.AppCompatActivity;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText noteInput;
    private EditText noteTitleInput;
    private Button saveButton;
    private TextView notesDisplay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicjalizacja DatabaseHelper
        dbHelper = new DatabaseHelper(this);

        noteInput = findViewById(R.id.noteInput);
        noteTitleInput = findViewById(R.id.noteTitleInput);
        saveButton = findViewById(R.id.saveButton);
        notesDisplay = findViewById(R.id.notesDisplay);

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addNote();
            }
        });

        // Wyświetl notatki przy starcie
        loadNotes();
    }

    private void addNote() {
        String noteText = noteInput.getText().toString();
        if (noteText.isEmpty()) {
            return;
        }

        // Uzyskanie dostępu do bazy danych w trybie zapisu
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // Użycie ContentValues do bezpiecznego wstawiania danych
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NOTE, noteText);

        // Wstawienie nowego wiersza
        db.insert(DatabaseHelper.TABLE_NOTES, null, values);
        db.close();

        // Wyczyść pole i odśwież listę
        noteInput.setText("");
        loadNotes();
    }

    private void loadNotes() {
        // Uzyskanie dostępu do bazy danych w trybie odczytu
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Zapytanie, które pobierze wszystkie dane z tabeli
        String[] projection = {DatabaseHelper.COLUMN_ID, DatabaseHelper.COLUMN_NOTE};
        Cursor cursor = db.query(
                DatabaseHelper.TABLE_NOTES,
                projection,
                null, null, null, null, null
        );

        StringBuilder notes = new StringBuilder();
        while (cursor.moveToNext()) {
            String note = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NOTE));
            notes.append(note).append("\n");
        }
        cursor.close();
        db.close();

        notesDisplay.setText(notes.toString());
    }
}