package com.example.musthave;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;

import com.bumptech.glide.Glide;
import com.example.musthave.data.CartManager;
import com.example.musthave.data.SessionManager;
import com.example.musthave.data.User;
import com.example.musthave.data.api.ApiCallback;
import com.example.musthave.data.api.ApiClient;
import com.example.musthave.data.api.ApiModels;
import com.example.musthave.ui.Sheets;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ProfileActivity extends BaseActivity {

    private long userId;
    private ImageView photoView;
    private TextView usernameView;
    private TextView nameView;
    private TextView birthView;
    private TextView savedCountView;
    private TextView ordersCountView;

    private final ActivityResultLauncher<PickVisualMediaRequest> pickPhoto =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), this::onPhotoPicked);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        userId = SessionManager.currentUserId(this);
        User user = SessionManager.currentUser(this);
        if (user == null) {
            Toast.makeText(this, "Faça login para ver seu perfil", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.profile_activity);
        photoView = findViewById(R.id.profilePhoto);
        usernameView = findViewById(R.id.profileUsername);
        nameView = findViewById(R.id.profileName);
        birthView = findViewById(R.id.profileBirthDate);
        savedCountView = findViewById(R.id.profileSavedCount);
        ordersCountView = findViewById(R.id.profileOrdersCount);

        showUser(user.username, user.birthDate);
        showPhoto(user.photoPath);

        View.OnClickListener choosePhoto = v -> pickPhoto.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build());
        photoView.setOnClickListener(choosePhoto);
        findViewById(R.id.profileEditPhotoButton).setOnClickListener(choosePhoto);
        findViewById(R.id.profileEditButton).setOnClickListener(v -> showEditSheet());

        View.OnClickListener openFavorites = v -> startActivity(new Intent(this, FavoritesActivity.class));
        View.OnClickListener openOrders = v -> startActivity(new Intent(this, OrdersActivity.class));
        findViewById(R.id.profileFavoritesStat).setOnClickListener(openFavorites);
        findViewById(R.id.profileFavoritesRow).setOnClickListener(openFavorites);
        findViewById(R.id.profileOrdersStat).setOnClickListener(openOrders);
        findViewById(R.id.profileOrdersRow).setOnClickListener(openOrders);

        findViewById(R.id.profileBackButton).setOnClickListener(v -> finish());
        findViewById(R.id.profileLogout).setOnClickListener(v -> {
            SessionManager.logout(this);
            goToLogin();
        });
        findViewById(R.id.profileDeleteAccount).setOnClickListener(v -> confirmDeleteAccount());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (savedCountView != null) {
            loadCounts();
        }
    }

    private void showUser(String username, String birthDate) {
        usernameView.setText("@" + username);
        nameView.setText(username);
        birthView.setText("Nascimento: " + birthDate);
    }

    private void loadCounts() {
        ApiClient.get(this).savedItems().enqueue(new ApiCallback<List<ApiModels.ClothingResponse>>(this) {
            @Override
            protected void onSuccess(List<ApiModels.ClothingResponse> body) {
                savedCountView.setText(String.valueOf(body != null ? body.size() : 0));
            }

            @Override
            protected void onError(int status, String message) {
                savedCountView.setText("–");
            }
        });
        ApiClient.get(this).orders().enqueue(new ApiCallback<List<ApiModels.OrderResponse>>(this) {
            @Override
            protected void onSuccess(List<ApiModels.OrderResponse> body) {
                ordersCountView.setText(String.valueOf(body != null ? body.size() : 0));
            }

            @Override
            protected void onError(int status, String message) {
                ordersCountView.setText("–");
            }
        });
    }

    private void showEditSheet() {
        User user = SessionManager.currentUser(this);
        if (user == null) {
            return;
        }
        BottomSheetDialog dialog = Sheets.create(this, R.layout.sheet_edit_profile);

        EditText usernameField = dialog.findViewById(R.id.editUsername);
        EditText birthField = dialog.findViewById(R.id.editBirthDate);
        View saveButton = dialog.findViewById(R.id.editSaveButton);
        usernameField.setText(user.username);
        birthField.setText(user.birthDate);
        birthField.setOnClickListener(v -> pickBirthDate(birthField));

        saveButton.setOnClickListener(v -> {
            String username = usernameField.getText().toString().trim();
            String birthDate = birthField.getText().toString().trim();
            saveButton.setEnabled(false);
            ApiClient.get(this)
                    .updateMe(new ApiModels.UpdateProfileRequest(username, birthDate))
                    .enqueue(new ApiCallback<ApiModels.UserResponse>(this) {
                        @Override
                        protected void onSuccess(ApiModels.UserResponse body) {
                            SessionManager.updateProfile(ProfileActivity.this, body.username, body.birthDate);
                            showUser(body.username, body.birthDate);
                            dialog.dismiss();
                            Toast.makeText(ProfileActivity.this, "Perfil atualizado", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        protected void onError(int status, String message) {
                            saveButton.setEnabled(true);
                            Map<String, String> errors = fieldErrors();
                            if (status == 400 && !errors.isEmpty()) {
                                usernameField.setError(errors.get("username"));
                                birthField.setError(errors.get("birthDate"));
                            } else if (status == 409) {
                                usernameField.setError(message);
                            } else {
                                super.onError(status, message);
                            }
                        }
                    });
        });

        dialog.show();
    }

    private void pickBirthDate(EditText field) {
        Calendar initial = Calendar.getInstance();
        String[] parts = field.getText().toString().split("/");
        if (parts.length == 3) {
            try {
                initial.set(Integer.parseInt(parts[2]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[0]));
            } catch (NumberFormatException ignored) {
            }
        }
        DatePickerDialog picker = new DatePickerDialog(this,
                (view, year, month, day) -> field.setText(
                        String.format(Locale.ROOT, "%02d/%02d/%04d", day, month + 1, year)),
                initial.get(Calendar.YEAR), initial.get(Calendar.MONTH), initial.get(Calendar.DAY_OF_MONTH));
        picker.getDatePicker().setMaxDate(System.currentTimeMillis());
        picker.show();
    }

    private void confirmDeleteAccount() {
        new AlertDialog.Builder(this)
                .setTitle("Excluir conta?")
                .setMessage("Sua conta, seus pedidos e seus favoritos serão apagados. Isso não pode ser desfeito.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (d, w) -> deleteAccount())
                .show();
    }

    private void deleteAccount() {
        ApiClient.get(this).deleteMe().enqueue(new ApiCallback<Void>(this) {
            @Override
            protected void onSuccess(Void body) {
                User user = SessionManager.currentUser(ProfileActivity.this);
                if (user != null && user.photoPath != null) {
                    new File(user.photoPath).delete();
                }
                SessionManager.setPhotoPath(ProfileActivity.this, userId, null);
                CartManager.clear(ProfileActivity.this);
                SessionManager.logout(ProfileActivity.this);
                Toast.makeText(ProfileActivity.this, "Conta excluída", Toast.LENGTH_SHORT).show();
                goToLogin();
            }
        });
    }

    private void goToLogin() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void onPhotoPicked(Uri uri) {
        if (uri == null) {
            return;
        }
        File newFile = new File(getFilesDir(), "profile_" + userId + "_" + System.currentTimeMillis() + ".jpg");
        try (InputStream in = getContentResolver().openInputStream(uri);
             OutputStream out = new FileOutputStream(newFile)) {
            if (in == null) {
                throw new IllegalStateException("Imagem indisponível");
            }
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
        } catch (Exception e) {
            newFile.delete();
            Toast.makeText(this, "Não foi possível usar essa foto", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = SessionManager.currentUser(this);
        if (user != null && user.photoPath != null) {
            new File(user.photoPath).delete();
        }
        SessionManager.setPhotoPath(this, userId, newFile.getAbsolutePath());
        showPhoto(newFile.getAbsolutePath());
    }

    private void showPhoto(String path) {
        if (path == null) {
            photoView.setImageResource(R.drawable.ic_profile_circle);
            photoView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            return;
        }
        photoView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Glide.with(this).load(new File(path)).centerCrop().into(photoView);
    }
}
