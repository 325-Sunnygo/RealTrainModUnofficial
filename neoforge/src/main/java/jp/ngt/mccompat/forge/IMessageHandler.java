package jp.ngt.mccompat.forge;

/** 旧 IMessageHandler */
public interface IMessageHandler<REQ extends IMessage, REPLY extends IMessage> {
    /** 返した物は送り主に届く */
    REPLY onMessage(REQ message, MessageContext ctx);
}
