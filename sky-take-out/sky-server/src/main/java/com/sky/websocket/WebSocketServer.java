package com.sky.websocket;

import org.springframework.stereotype.Component;

import javax.websocket.OnClose;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;


@Component
@ServerEndpoint("/ws/{sid}")
public class WebSocketServer {
    //1、保证所有在线客户端连接
    private static Map<String,Session> sessionMap = new HashMap<>();

    //2、连接建立
    @OnOpen
    public void onOpen(Session session, @PathParam("sid") String sid){
        System.out.println("客户端："+sid+"建立连接");
        sessionMap.put(sid,session);
    }
    //3、收到客户端消息
    @OnMessage
    public void onMessage(String message,@PathParam("sid") String sid){
        System.out.println("收到来自客户端："+sid+"的消息："+message);
    }
    //4、连接关闭
    @OnClose
    public void onClose(@PathParam("sid")String sid){
        System.out.println("连接断开："+sid);
        sessionMap.remove(sid);
    }
    //5、群发消息
    public void sendToAllClient(String message){
        Collection<Session> sessions = sessionMap.values();
        for(Session session:sessions){
            try{
                session.getBasicRemote().sendText(message);
            }catch(Exception e){
                e.printStackTrace();
            }

        }
    }

}
