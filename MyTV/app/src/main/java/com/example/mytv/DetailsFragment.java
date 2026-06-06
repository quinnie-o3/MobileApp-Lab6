package com.example.mytv;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.core.content.ContextCompat;
import androidx.leanback.app.BackgroundManager;
import androidx.leanback.app.DetailsSupportFragment;
import androidx.leanback.widget.Action;
import androidx.leanback.widget.ArrayObjectAdapter;
import androidx.leanback.widget.ClassPresenterSelector;
import androidx.leanback.widget.DetailsOverviewRow;
import androidx.leanback.widget.FullWidthDetailsOverviewRowPresenter;
import androidx.leanback.widget.FullWidthDetailsOverviewSharedElementHelper;
import androidx.leanback.widget.ListRow;
import androidx.leanback.widget.ListRowPresenter;

import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;

public class DetailsFragment extends DetailsSupportFragment {

    private static final long ACTION_WATCH = 1;
    private static final long ACTION_TRAILER = 2;

    private Movie selectedMovie;
    private BackgroundManager backgroundManager;
    private ArrayObjectAdapter adapter;

    private Target posterTarget;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        selectedMovie = (Movie) requireActivity()
                .getIntent()
                .getSerializableExtra(DetailsActivity.MOVIE);

        setupBackground();
        setupAdapter();
    }

    private void setupBackground() {
        backgroundManager = BackgroundManager.getInstance(requireActivity());
        backgroundManager.attach(requireActivity().getWindow());

        if (selectedMovie != null) {
            Picasso.get()
                    .load(selectedMovie.getBackgroundImageUrl())
                    .resize(1280, 720)
                    .centerCrop()
                    .into(backgroundManager);
        }
    }

    private void setupAdapter() {
        FullWidthDetailsOverviewRowPresenter detailsPresenter =
                new FullWidthDetailsOverviewRowPresenter(new DetailsDescriptionPresenter());

        detailsPresenter.setBackgroundColor(Color.rgb(30, 30, 30));

        FullWidthDetailsOverviewSharedElementHelper helper =
                new FullWidthDetailsOverviewSharedElementHelper();
        detailsPresenter.setListener(helper);
        detailsPresenter.setParticipatingEntranceTransition(false);
        detailsPresenter.setActionsBackgroundColor(Color.rgb(20, 20, 20));

        ClassPresenterSelector presenterSelector = new ClassPresenterSelector();
        presenterSelector.addClassPresenter(DetailsOverviewRow.class, detailsPresenter);
        presenterSelector.addClassPresenter(ListRow.class, new ListRowPresenter());

        adapter = new ArrayObjectAdapter(presenterSelector);

        DetailsOverviewRow detailsOverview = new DetailsOverviewRow(selectedMovie);

        detailsOverview.setImageDrawable(
                ContextCompat.getDrawable(requireContext(), R.drawable.default_background)
        );

        loadPoster(detailsOverview);

        ArrayObjectAdapter actionAdapter = new ArrayObjectAdapter();
        actionAdapter.add(new Action(ACTION_WATCH, "Watch"));
        actionAdapter.add(new Action(ACTION_TRAILER, "Trailer"));
        detailsOverview.setActionsAdapter(actionAdapter);

        adapter.add(detailsOverview);

        setAdapter(adapter);
    }

    private void loadPoster(final DetailsOverviewRow detailsOverview) {
        posterTarget = new Target() {
            @Override
            public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
                detailsOverview.setImageBitmap(requireContext(), bitmap);
                adapter.notifyArrayItemRangeChanged(0, adapter.size());
            }

            @Override
            public void onBitmapFailed(Exception e, Drawable errorDrawable) {
                detailsOverview.setImageDrawable(errorDrawable);
            }

            @Override
            public void onPrepareLoad(Drawable placeHolderDrawable) {
                detailsOverview.setImageDrawable(placeHolderDrawable);
            }
        };

        Picasso.get()
                .load(selectedMovie.getCardImageUrl())
                .resize(274, 400)
                .centerCrop()
                .error(R.drawable.default_background)
                .into(posterTarget);
    }
}