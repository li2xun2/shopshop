package cn.com.wucheer.yicheng.framework.websocket.core.sender.local;

import cn.com.wucheer.yicheng.framework.websocket.core.sender.AbstractWebSocketMessageSender;
import cn.com.wucheer.yicheng.framework.websocket.core.sender.WebSocketMessageSender;
import cn.com.wucheer.yicheng.framework.websocket.core.session.WebSocketSessionManager;

/**
 * 本地的 {@link WebSocketMessageSender} 实现类
 *
 * 注意：仅仅适合单机场景！！！
 *
 * @author kanen
 */
public class LocalWebSocketMessageSender extends AbstractWebSocketMessageSender {

    public LocalWebSocketMessageSender(WebSocketSessionManager sessionManager) {
        super(sessionManager);
    }

}
