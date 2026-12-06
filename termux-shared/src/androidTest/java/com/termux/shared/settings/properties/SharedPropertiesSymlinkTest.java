package com.termux.shared.settings.properties;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import android.system.Os;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;

import java.io.File;
import java.util.Collections;

@RunWith(AndroidJUnit4.class)
public class SharedPropertiesSymlinkTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void acceptsSymlinkToReadableFileInsideAllowedDirectory() throws Exception {
        File allowedDirectory = new File(temporaryFolder.getRoot(), "app-files");
        File targetDirectory = new File(allowedDirectory, "dotfiles");
        assertEquals(true, targetDirectory.mkdirs());

        File target = new File(targetDirectory, "termux.properties");
        assertEquals(true, target.createNewFile());

        File linkDirectory = new File(allowedDirectory, ".termux");
        assertEquals(true, linkDirectory.mkdir());
        File link = new File(linkDirectory, "termux.properties");
        Os.symlink(target.getAbsolutePath(), link.getAbsolutePath());

        File selected = SharedProperties.getPropertiesFileFromList(
            Collections.singletonList(link.getAbsolutePath()), "SharedPropertiesSymlinkTest", allowedDirectory);

        assertNotNull(selected);
        assertEquals(target.getCanonicalPath(), selected.getCanonicalPath());
    }

    @Test
    public void rejectsSymlinkOutsideAllowedDirectory() throws Exception {
        File allowedDirectory = new File(temporaryFolder.getRoot(), "app-files");
        assertEquals(true, allowedDirectory.mkdir());
        File outsideTarget = new File(temporaryFolder.getRoot(), "outside.properties");
        assertEquals(true, outsideTarget.createNewFile());
        File link = new File(allowedDirectory, "termux.properties");
        Os.symlink(outsideTarget.getAbsolutePath(), link.getAbsolutePath());

        assertNull(SharedProperties.getPropertiesFileFromList(
            Collections.singletonList(link.getAbsolutePath()), "SharedPropertiesSymlinkTest", allowedDirectory));
    }

    @Test
    public void rejectsDanglingSymlink() throws Exception {
        File allowedDirectory = new File(temporaryFolder.getRoot(), "app-files");
        assertEquals(true, allowedDirectory.mkdir());
        File link = new File(allowedDirectory, "termux.properties");
        Os.symlink(new File(allowedDirectory, "missing.properties").getAbsolutePath(), link.getAbsolutePath());

        assertNull(SharedProperties.getPropertiesFileFromList(
            Collections.singletonList(link.getAbsolutePath()), "SharedPropertiesSymlinkTest", allowedDirectory));
    }

    @Test
    public void rejectsSymlinkToDirectory() throws Exception {
        File allowedDirectory = new File(temporaryFolder.getRoot(), "app-files");
        assertEquals(true, allowedDirectory.mkdir());
        File targetDirectory = new File(allowedDirectory, "dotfiles");
        assertEquals(true, targetDirectory.mkdir());
        File link = new File(allowedDirectory, "termux.properties");
        Os.symlink(targetDirectory.getAbsolutePath(), link.getAbsolutePath());

        assertNull(SharedProperties.getPropertiesFileFromList(
            Collections.singletonList(link.getAbsolutePath()), "SharedPropertiesSymlinkTest", allowedDirectory));
    }
}
