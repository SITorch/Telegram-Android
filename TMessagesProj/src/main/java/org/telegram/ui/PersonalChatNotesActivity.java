package org.telegram.ui;

import android.content.Context;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.PersonalTweaks;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

public class PersonalChatNotesActivity extends UniversalFragment {

    private static final int ID_ADD_NOTE = 1;
    private static final int ID_NOTE_BASE = 100;

    private ArrayList<PersonalTweaks.ChatNote> notes = new ArrayList<>();

    @Override
    protected CharSequence getTitle() {
        return "Private Chat Notes";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        notes = PersonalTweaks.getChatNotes();
        items.add(UItem.asButton(ID_ADD_NOTE, R.drawable.msg_list, "Add New Private Note"));
        items.add(UItem.asShadow("Stored 100% locally on your device. Never sent to Telegram servers. Tap a note to edit or long-press to delete."));

        if (notes.isEmpty()) {
            items.add(UItem.asShadow("No notes yet. Tap 'Add New Private Note' to create your first note."));
            return;
        }

        items.add(UItem.asHeader("Saved Notes (" + notes.size() + ")"));
        for (int i = 0; i < notes.size(); i++) {
            PersonalTweaks.ChatNote n = notes.get(i);
            String preview = TextUtils.isEmpty(n.note) ? "(empty)" : n.note;
            if (preview.length() > 48) {
                preview = preview.substring(0, 48) + "…";
            }
            items.add(UItem.asButton(ID_NOTE_BASE + i, R.drawable.msg_info, n.title, preview));
        }
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_ADD_NOTE) {
            showNoteDialog(null);
            return;
        }
        int idx = item.id - ID_NOTE_BASE;
        if (idx >= 0 && idx < notes.size()) {
            showNoteDialog(notes.get(idx));
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        int idx = item.id - ID_NOTE_BASE;
        if (idx >= 0 && idx < notes.size() && getParentActivity() != null) {
            PersonalTweaks.ChatNote note = notes.get(idx);
            new AlertDialog.Builder(getParentActivity())
                    .setTitle("Delete Note")
                    .setMessage("Delete note \"" + note.title + "\"?")
                    .setPositiveButton("Delete", (d, w) -> {
                        PersonalTweaks.deleteChatNote(note.id);
                        listView.adapter.update(true);
                        BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Note deleted.").show();
                    })
                    .setNegativeButton(LocaleController.getString(R.string.Cancel), null)
                    .show();
            return true;
        }
        return false;
    }

    private void showNoteDialog(PersonalTweaks.ChatNote existing) {
        Context ctx = getParentActivity();
        if (ctx == null) {
            return;
        }
        LinearLayout layout = new LinearLayout(ctx);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(20);
        layout.setPadding(pad, AndroidUtilities.dp(8), pad, AndroidUtilities.dp(4));

        EditText titleInput = new EditText(ctx);
        titleInput.setHint("Chat name or User ID");
        titleInput.setSingleLine(true);
        titleInput.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        titleInput.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));
        if (existing != null) {
            titleInput.setText(existing.title);
        }

        EditText bodyInput = new EditText(ctx);
        bodyInput.setHint("Private note...");
        bodyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        bodyInput.setMinLines(3);
        bodyInput.setMaxLines(6);
        bodyInput.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        bodyInput.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteHintText));
        if (existing != null) {
            bodyInput.setText(existing.note);
        }

        layout.addView(titleInput);
        layout.addView(bodyInput);

        AlertDialog.Builder builder = new AlertDialog.Builder(ctx)
                .setTitle(existing == null ? "New Private Note" : "Edit Private Note")
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    String title = titleInput.getText().toString().trim();
                    String body = bodyInput.getText().toString().trim();
                    String id = existing != null ? existing.id : String.valueOf(System.currentTimeMillis());
                    PersonalTweaks.saveChatNote(id, title, body);
                    listView.adapter.update(true);
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Note saved locally.").show();
                })
                .setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        if (existing != null) {
            builder.setNeutralButton("Delete", (d, w) -> {
                PersonalTweaks.deleteChatNote(existing.id);
                listView.adapter.update(true);
            });
        }
        showDialog(builder.create());
    }
}
