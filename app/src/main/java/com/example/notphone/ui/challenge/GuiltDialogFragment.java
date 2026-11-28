package com.example.notphone.ui.challenge;
import android.app.Dialog;import android.os.Bundle;import androidx.fragment.app.DialogFragment;import androidx.appcompat.app.AlertDialog;import com.example.notphone.R;import com.example.notphone.logic.ChaosSettings;
public class GuiltDialogFragment extends DialogFragment {
 @Override public Dialog onCreateDialog(Bundle b){return new AlertDialog.Builder(requireContext()).setTitle(R.string.challenge_guilt_title).setMessage(ChaosSettings.isOn(requireContext())?R.string.challenge_guilt_message:R.string.challenge_guilt_safe).setPositiveButton(android.R.string.ok,null).create();}
}
