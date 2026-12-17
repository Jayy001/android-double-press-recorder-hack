package dev.skii.powerrec;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.MediaStore;

// Launcher icon and wallet target/settings activity: just opens Pixel Recorder's record screen.
public class CameraTrigger extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        startActivity(new Intent(MediaStore.Audio.Media.RECORD_SOUND_ACTION));
        finish();
    }
}
