package com.example.photos41androd;

import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.util.Log;
import android.view.*;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.io.InputStream;
import java.util.ArrayList;

public class PhotoAdapter extends RecyclerView.Adapter<PhotoAdapter.PhotoViewHolder> {

    public interface OnPhotoClickListener {
        void onPhotoClick(int position);
    }

    public interface OnPhotoLongClickListener {
        void onPhotoLongClick(int position);
    }

    private final ArrayList<Photo> photos;
    private final OnPhotoClickListener clickListener;
    private final OnPhotoLongClickListener longClickListener;

    public PhotoAdapter(ArrayList<Photo> photos,
                        OnPhotoClickListener clickListener,
                        OnPhotoLongClickListener longClickListener) {
        this.photos = photos;
        this.clickListener = clickListener;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.photo_item, parent, false);
        return new PhotoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position) {
        Uri uri = photos.get(position).getUri();
        ContentResolver resolver = holder.imageView.getContext().getContentResolver();

        try (InputStream inputStream = resolver.openInputStream(uri)) {
            if (inputStream != null) {
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                Bitmap thumbnail = ThumbnailUtils.extractThumbnail(bitmap, 200, 200);
                holder.imageView.setImageBitmap(thumbnail);
            }
        } catch (Exception e) {
            Log.e("PhotoAdapter", "Failed to load image thumbnail", e);
            holder.imageView.setImageResource(R.drawable.placeholder);
        }
    }

    @Override
    public int getItemCount() {
        return photos.size();
    }

    class PhotoViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        public PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.photoImageView);

            itemView.setOnClickListener(v -> {
                if (clickListener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    clickListener.onPhotoClick(getAdapterPosition());
                }
            });

            itemView.setOnLongClickListener(v -> {
                if (longClickListener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    longClickListener.onPhotoLongClick(getAdapterPosition());
                }
                return true;
            });
        }
    }
}
