package ru.kursu.carsharing.ui.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

import ru.kursu.carsharing.R;
import ru.kursu.carsharing.data.Repository;
import ru.kursu.carsharing.data.model.ExtraService;
import ru.kursu.carsharing.ui.adapters.ServiceAdapter;

/** Администратор: справочник дополнительных услуг (добавление и удаление). */
public class AdminServicesFragment extends Fragment {
    private Repository repository;
    private ServiceAdapter adapter;
    private TextView tvEmpty;
    private ProgressBar progress;
    private AlertDialog dialog;

    public AdminServicesFragment() {
        super(R.layout.fragment_list);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = Repository.getInstance(requireContext());

        RecyclerView rvList = view.findViewById(R.id.rvList);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        progress = view.findViewById(R.id.progress);
        FloatingActionButton fab = view.findViewById(R.id.fabAdd);

        rvList.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ServiceAdapter(this::confirmDelete);
        rvList.setAdapter(adapter);

        fab.setVisibility(View.VISIBLE);
        fab.setOnClickListener(v -> showAddDialog());
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    @Override
    public void onDestroyView() {
        if (dialog != null) {
            dialog.dismiss();
        }
        super.onDestroyView();
    }

    private void load() {
        if (getView() == null) {
            return;
        }
        progress.setVisibility(View.VISIBLE);
        repository.getServices(services -> {
            if (!isAdded() || getView() == null) {
                return;
            }
            progress.setVisibility(View.GONE);
            List<ExtraService> list = services == null ? new ArrayList<>() : services;
            adapter.submit(list);
            tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void showAddDialog() {
        View content = getLayoutInflater().inflate(R.layout.dialog_service, null);
        TextInputLayout tilName = content.findViewById(R.id.tilServiceName);
        TextInputLayout tilPrice = content.findViewById(R.id.tilServicePrice);
        TextInputEditText etName = content.findViewById(R.id.etServiceName);
        TextInputEditText etPrice = content.findViewById(R.id.etServicePrice);

        dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.add_service)
                .setView(content)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.setOnShowListener(d ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                    String name = etName.getText() == null ? "" : etName.getText().toString().trim();
                    String priceText = etPrice.getText() == null ? "" : etPrice.getText().toString().trim();
                    boolean valid = true;
                    if (name.isEmpty()) {
                        tilName.setError(getString(R.string.error_required));
                        valid = false;
                    } else {
                        tilName.setError(null);
                    }
                    int price = 0;
                    try {
                        price = Integer.parseInt(priceText);
                    } catch (NumberFormatException ignored) {
                        // price останется 0 и не пройдёт проверку ниже
                    }
                    if (price <= 0) {
                        tilPrice.setError(getString(R.string.error_price));
                        valid = false;
                    } else {
                        tilPrice.setError(null);
                    }
                    if (!valid) {
                        return;
                    }
                    repository.addService(name, price, id -> {
                        if (!isAdded() || getView() == null) {
                            return;
                        }
                        int message;
                        if (id == null) {
                            message = R.string.error_generic;
                        } else if (id == -1) {
                            message = R.string.error_service_exists;
                        } else {
                            message = R.string.service_added;
                        }
                        Snackbar.make(requireView(), message, Snackbar.LENGTH_SHORT).show();
                        load();
                    });
                    dialog.dismiss();
                }));
        dialog.show();
    }

    private void confirmDelete(ExtraService service) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.confirm_delete_title)
                .setMessage(getString(R.string.confirm_delete_service_fmt, service.name))
                .setPositiveButton(R.string.delete, (d, which) ->
                        repository.deleteService(service.id, ok -> {
                            if (!isAdded() || getView() == null) {
                                return;
                            }
                            Snackbar.make(requireView(),
                                    ok != null && ok ? R.string.service_deleted : R.string.error_generic,
                                    Snackbar.LENGTH_SHORT).show();
                            load();
                        }))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
