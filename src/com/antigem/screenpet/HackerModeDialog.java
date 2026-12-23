package com.antigem.screenpet;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;
import java.io.File;

public class HackerModeDialog {
    private EditText input;
    private String apiKey = "";
    private boolean inHackerMode = false;
    private int commandCount = 0;
    private final Context context;
    private final OnCommandSentListener listener;
    private AlertDialog dialog;

    @FunctionalInterface
    public interface OnCommandSentListener {
        void onCommandSent(String command);
    }

    public HackerModeDialog(Context context, OnCommandSentListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void show() {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_hacker_input, null);

        input = view.findViewById(R.id.hackerInput);
        TextView status = view.findViewById(R.id.hackerStatus);
        Button sendBtn = view.findViewById(R.id.hackerSend);
        Button cancelBtn = view.findViewById(R.id.hackerCancel);

        input.setText(apiKey);
        input.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) {
                apiKey = s.toString();
            }
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
        });

        sendBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String txt = input.getText().toString().trim();
                if (txt.isEmpty()) return;

                if (txt.equalsIgnoreCase("Linuxer") && !inHackerMode) {
                    activateHackerMode();
                    return;
                }

                if (inHackerMode) {
                    String result = processCommand(txt);
                    Toast.makeText(context, result, Toast.LENGTH_LONG).show();
                    input.setText("");
                    commandCount++;
                } else {
                    if (listener != null) {
                        listener.onCommandSent(txt);
                    }
                }
                dialog.dismiss();
            }
        });

        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
            }
        });

        builder.setView(view);

        dialog = builder.create();
        dialog.show();
    }

    private void activateHackerMode() {
        inHackerMode = true;
        String activateMsg = "🔓 Hacker mode activated! Terminal interface online.";
        input.setText(activateMsg);
        input.setSelection(activateMsg.length());
        Toast.makeText(context, "Hacker mode activated!", Toast.LENGTH_SHORT).show();
    }

    private String processCommand(String cmd) {
        commandCount++;
        String lower = cmd.toLowerCase().trim();

        if (lower.startsWith("cat ")) {
            String path = lower.substring(4).trim();
            File f = new File(context.getFilesDir(), path);
            if (f.exists()) {
                return "File exists: " + f.length() + " bytes - " + f.getName();
            }
            return "File not found: " + path;
        } else if (lower.startsWith("echo ")) {
            return "linux@screenpet:~$ " + cmd + "\n# echo executed (simulated)";
        } else if (lower.startsWith("ls")) {
            File[] files = context.getFilesDir().listFiles();
            if (files == null || files.length == 0) return "Directory is empty";
            StringBuilder sb = new StringBuilder("Files in your app folder:\n");
            for (int i = 0; i < Math.min(files.length, 10); i++) {
                sb.append("- ").append(files[i].getName()).append("\n");
            }
            if (files.length > 10) sb.append("... and ").append(files.length - 10).append(" more");
            return sb.toString();
        } else if (lower.startsWith("pkg install ") || lower.startsWith("apt-get install ") || lower.startsWith("apk install ")) {
            String pkg = lower.replaceAll("^(pkg install |apt-get install |apk install )", "").trim();
            return "Package manager simulation: 'pkg install " + pkg + "' - installing " + pkg + " (simulated)";
        } else if (lower.equals("clear") || lower.equals("reset")) {
            return "";
        } else if (lower.equals("help")) {
            return "Available simulated commands:\n" +
                   "  cat <path> - read a file from app private storage\n" +
                   "  ls - list files\n" +
                   "  echo <text> - echo text\n" +
                   "  pkg install <pkg> - simulate package install\n" +
                   "  clear - clear terminal\n" +
                   "  help - show this help";
        } else if (lower.startsWith("mkdir ")) {
            String dir = lower.substring(4).trim();
            new File(context.getFilesDir(), dir).mkdirs();
            return "Directory created: " + dir;
        } else if (lower.startsWith("rm ")) {
            String path = lower.substring(3).trim();
            File f = new File(context.getFilesDir(), path);
            if (f.delete()) return "Deleted: " + path;
            return "Failed to delete: " + path;
        } else {
            return "linux@screenpet:~$ " + cmd + "\n# Command executed (simulated).\n";
        }
    }
}
