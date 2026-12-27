package com.example.personalexpensetracker;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class ExpenseContentProvider extends ContentProvider {

    public static final String AUTHORITY = "com.example.personalexpensetracker.provider";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/expenses");

    private static final int EXPENSES = 100;
    private static final int EXPENSE_ID = 101;

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        uriMatcher.addURI(AUTHORITY, "expenses", EXPENSES);
        uriMatcher.addURI(AUTHORITY, "expenses/#", EXPENSE_ID);
    }

    private DatabaseHelper dbHelper;

    @Override
    public boolean onCreate() {
        if (getContext() != null) {
            dbHelper = new DatabaseHelper(getContext());
            return true;
        }
        return false;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;

        int match = uriMatcher.match(uri);
        switch (match) {
            case EXPENSES:
                cursor = db.query("expenses", projection, selection, selectionArgs, null, null,
                        sortOrder != null ? sortOrder : "id DESC");
                break;
            case EXPENSE_ID:
                selection = "id=?";
                selectionArgs = new String[]{String.valueOf(ContentUris.parseId(uri))};
                cursor = db.query("expenses", projection, selection, selectionArgs, null, null, sortOrder);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        if (getContext() != null) {
            cursor.setNotificationUri(getContext().getContentResolver(), uri);
        }
        return cursor;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        switch (uriMatcher.match(uri)) {
            case EXPENSES:
                return "vnd.android.cursor.dir/vnd." + AUTHORITY + ".expenses";
            case EXPENSE_ID:
                return "vnd.android.cursor.item/vnd." + AUTHORITY + ".expenses";
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        if (uriMatcher.match(uri) != EXPENSES) {
            throw new IllegalArgumentException("Insertion not supported for " + uri);
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = db.insert("expenses", null, values);

        if (id > 0) {
            Uri itemUri = ContentUris.withAppendedId(CONTENT_URI, id);
            if (getContext() != null) {
                getContext().getContentResolver().notifyChange(uri, null);
            }
            return itemUri;
        }
        return null;
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsDeleted;

        switch (uriMatcher.match(uri)) {
            case EXPENSES:
                rowsDeleted = db.delete("expenses", selection, selectionArgs);
                break;
            case EXPENSE_ID:
                selection = "id=?";
                selectionArgs = new String[]{String.valueOf(ContentUris.parseId(uri))};
                rowsDeleted = db.delete("expenses", selection, selectionArgs);
                break;
            default:
                throw new IllegalArgumentException("Deletion not supported for " + uri);
        }

        if (rowsDeleted > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return rowsDeleted;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsUpdated;

        switch (uriMatcher.match(uri)) {
            case EXPENSES:
                rowsUpdated = db.update("expenses", values, selection, selectionArgs);
                break;
            case EXPENSE_ID:
                selection = "id=?";
                selectionArgs = new String[]{String.valueOf(ContentUris.parseId(uri))};
                rowsUpdated = db.update("expenses", values, selection, selectionArgs);
                break;
            default:
                throw new IllegalArgumentException("Update not supported for " + uri);
        }

        if (rowsUpdated > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return rowsUpdated;
    }
}
