package kedaikopi.util;

import kedaikopi.model.Pengguna;

/**
 * Menyimpan informasi pengguna yang sedang login.
 */
public final class SessionManager {
    private static Pengguna currentUser;

    private SessionManager() {
    }

    public static Pengguna getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(Pengguna user) {
        currentUser = user;
    }

    public static boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    public static void clear() {
        currentUser = null;
    }
}
