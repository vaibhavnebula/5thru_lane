package com.a5thru.a5thrupaymentapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.a5thru.a5thrupaymentapp.R;
import com.a5thru.a5thrupaymentapp.models.Outlet;

import java.util.ArrayList;

public class OutletListAdapter extends BaseAdapter {
    private Context mContext;
    private LayoutInflater mInflater;
    private ArrayList<Outlet> mDataSource;
    public int checkedListIndex = -1111;

    public OutletListAdapter(Context mContext, ArrayList<Outlet> mDataSource) {
        this.mContext = mContext;
        this.mInflater = (LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        this.mDataSource = mDataSource;
    }

    @Override
    public int getCount() {
        return mDataSource.size();
    }

    @Override
    public Object getItem(int position) {
        return mDataSource.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        ViewHolder holder;

        if (convertView == null) {

            // Inflate the custom row layout from your XML.
            convertView = mInflater.inflate(R.layout.outletselection, parent, false);

            // create a new "Holder" with subviews
            holder = new ViewHolder();
            holder.outletNameTextView = (TextView) convertView.findViewById(R.id.outletNameTextView);
            holder.outletAddressTextView = (TextView) convertView.findViewById(R.id.outletAddressTextView);
            holder.selectionImageView = (ImageView) convertView.findViewById(R.id.checkImageView);

            // hang onto this holder for future recyclage
            convertView.setTag(holder);
        }
        else {
            // skip all the expensive inflation/findViewById and just get the holder you already made
            holder = (ViewHolder) convertView.getTag();

            holder.selectionImageView.setVisibility(View.INVISIBLE);

            if (checkedListIndex != position)
                holder.selectionImageView.setVisibility(View.INVISIBLE);
            else holder.selectionImageView.setVisibility(View.VISIBLE);
        }

        Outlet outlet = (Outlet) getItem(position);

        holder.outletNameTextView.setText(outlet.name);
        holder.outletAddressTextView.setText(outlet.address + ", " + outlet.state + ", " + outlet.country);
        holder.selectionImageView.setImageResource(R.drawable.greencheck);

        return convertView;
    }

    public static class ViewHolder {
        public TextView outletNameTextView;
        public TextView outletAddressTextView;
        public ImageView selectionImageView;
    }
}
