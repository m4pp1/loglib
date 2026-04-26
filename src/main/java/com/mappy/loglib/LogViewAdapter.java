package com.mappy.loglib;

import android.content.Context;
import android.graphics.Color;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.BackgroundColorSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.IdRes;
import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;

import com.mappy.loglib.R;

import java.text.ParseException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;

public class LogViewAdapter extends ArrayAdapter<String>
{
    public int mSearchLine = 0;

    final SimpleDateFormat mDefaultDateFormat = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy"); // https://stackoverflow.com/a/56253753
    final SimpleDateFormat mShortDateFormat = new SimpleDateFormat("MMM dd HH:mm:ss");
    final Context mContext;
    final ArrayList<String> mStrings;
    final LayoutInflater mInflater;
    String mLowerSearchString = "";

    private class Line
    {
        public Line(String line)
        {
            ParsePosition pos = new ParsePosition(0);
            Date date = mDefaultDateFormat.parse(line, pos);

            int index = pos.getIndex();
            if (index == 0)
            {
                //Log.d("LogViewAdapater", "Error parsing: " + line); << reliably happens on continuation lines
                mTime = "?";
                mShortTime = "?";
                mText = line;
            }
            else
            {
                mTime = line.substring(0, index);
                mShortTime = mShortDateFormat.format(date);
                mText = line.substring(index + 1);
            }
        }

        public String mTime;
        public String mShortTime;
        public String mText;
    };

    public LogViewAdapter(
        Context applicationContext,
        @LayoutRes int resource,
        @IdRes int textViewResourceId,
        ArrayList<String> strings)
    {
        super(applicationContext, resource, textViewResourceId, strings);

        mContext = applicationContext;
        mStrings = strings;
        mInflater = LayoutInflater.from(applicationContext);

        String nowText = Calendar.getInstance().getTime().toString();
    }

    @NonNull
    @Override
    public View getView(int position, View view, @NonNull ViewGroup parent)
    {
        boolean needsSetWidth = false;
        if (view == null)
        {
            // token amount of recycling:
            // note if you're tempted (again) to rework this into RecyclerView
            // remember that doesn't have selection (scroll position)
            view = mInflater.inflate(R.layout.log_entry, parent, false);
            needsSetWidth = true;
        }

        String fullText = getItem(position);
        Line line = new Line(fullText);

        TextView timeTextView = view.findViewById(R.id.log_time);
        TextView textTextView = view.findViewById(R.id.log_text);
        timeTextView.setText(line.mShortTime);

        // fake columns: set log_time to a constant width, regardless of scaling settings
        if (needsSetWidth)
        {
            String wideText = getContext().getResources().getString(R.string.wide_time);
            android.graphics.Paint paint = timeTextView.getPaint();
            int widthPixels = Math.round(paint.measureText(wideText));
            ViewGroup.LayoutParams layoutParams = timeTextView.getLayoutParams();
            layoutParams.width = widthPixels;
            timeTextView.setLayoutParams(layoutParams);
        }

        // highlight search result text
        String text = line.mText;
        String lowerText = null;
        boolean needsSpans = (mLowerSearchString.length() > 0);
        if (needsSpans)
        {
            lowerText = text.toLowerCase();
            needsSpans = lowerText.contains(mLowerSearchString);
        }
        if (needsSpans)
        {
            Spannable spannable = new SpannableString(text);
            int color = (position == mSearchLine) ? Color.CYAN : Color.MAGENTA;

            int start = 0, next;
            int length = mLowerSearchString.length();
            while( (next = lowerText.indexOf(mLowerSearchString, start)) != -1 )
            {
                spannable.setSpan(new BackgroundColorSpan(color), next, next + length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

                start = next + 1;
            }
            textTextView.setText(spannable, TextView.BufferType.SPANNABLE);
        }
        else
            textTextView.setText(text);

        return view;
    }

    public void onItemClick(View view, int position, long id)
    {
        String text = getItem(position);
        Line line = new Line(text);

        Toast.makeText(mContext, line.mTime, Toast.LENGTH_SHORT).show();
    }

    public void setSearchString(String searchString)
    {
        mLowerSearchString = searchString.toLowerCase();
        notifyDataSetChanged();
    }

    public boolean hasSearchString()
    {
        return mLowerSearchString.length() > 0;
    }

    public boolean matchesSearchString(String text)
    {
        String lowerText = text.toLowerCase();
        return lowerText.contains(mLowerSearchString);
    }
}
