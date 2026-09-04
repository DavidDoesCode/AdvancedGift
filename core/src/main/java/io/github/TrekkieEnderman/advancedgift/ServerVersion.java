/*
 * Copyright (c) 2025 TrekkieEnderman
 *
 *     This program is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package io.github.TrekkieEnderman.advancedgift;

import org.bukkit.Bukkit;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ServerVersion {

    // Bukkit version is major.minor.revision. Until 1.21.x this was 1.x.y; from 26.1 it is year.minor.
    // Always compare with isAtLeast() so 26.2 is treated as newer than 1.21, not as "1.2".
    // Paper 26.x strings look like 26.2.build.121-stable; only the leading numeric parts are used.
    private static final Pattern VERSION_PATTERN = Pattern.compile("^(\\d+)\\.(\\d+)(?:\\.(\\d+))?");
    private final int MAJOR;
    private final int MINOR;
    private final int REVISION;
    private final String NMS;
    private static ServerVersion instance;

    private ServerVersion() {
        String bukkitVersion = Bukkit.getServer().getBukkitVersion();
        Matcher matcher = VERSION_PATTERN.matcher(bukkitVersion);
        if (matcher.find()) {
            MAJOR = Integer.parseInt(matcher.group(1));
            MINOR = Integer.parseInt(matcher.group(2));
            REVISION = matcher.group(3) != null ? Integer.parseInt(matcher.group(3)) : 0;
        } else {
            Bukkit.getLogger().warning("[AdvancedGift] Unable to parse Bukkit version '" + bukkitVersion + "'. Treating as 0.0.0.");
            MAJOR = 0;
            MINOR = 0;
            REVISION = 0;
        }

        // Get the NMS version if it exists, otherwise mark it as "unknown"
        String packageName = Bukkit.getServer().getClass().getPackage().getName();
        String temp = packageName.replace("org.bukkit.craftbukkit", "").replace(".", "");
        NMS = !temp.isEmpty() ? temp : "unknown";
    }

    static void init() {
        if (instance == null) instance = new ServerVersion();
    }

    public static int getMajorVersion() {
        return instance.MAJOR;
    }

    public static int getMinorVersion() {
        return instance.MINOR;
    }

    public static int getRevisionVersion() {
        return instance.REVISION;
    }

    public static String getNMSVersion() {
        return instance.NMS;
    }

    public static boolean isAtLeast(int major, int minor) {
        return isAtLeast(major, minor, 0);
    }

    public static boolean isAtLeast(int major, int minor, int revision) {
        if (instance.MAJOR != major) return instance.MAJOR > major;
        if (instance.MINOR != minor) return instance.MINOR > minor;
        return instance.REVISION >= revision;
    }
}
