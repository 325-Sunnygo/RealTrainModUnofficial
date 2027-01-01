package jp.ngt.rtm.network;

/** サーバーに繋がっているか */
public final class ConnectionManager {
    public static final ConnectionManager INSTANCE = new ConnectionManager();

    private boolean serverConnection;

    private ConnectionManager() {
    }

    public boolean isConnectedToServer() {
        return this.serverConnection;
    }

    public void onConnectedToServer(boolean isLocal) {
        this.serverConnection = true;
    }

    public void onConnectedFromClient(boolean isLocal) {
    }
}
