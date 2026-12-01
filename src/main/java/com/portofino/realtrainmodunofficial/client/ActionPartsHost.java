package com.portofino.realtrainmodunofficial.client;

import jp.ngt.ngtlib.renderer.model.PolygonModel;
import jp.ngt.rtm.render.Parts;

import javax.script.ScriptEngine;
import java.util.List;

/** ActionParts renderingscript common */
public interface ActionPartsHost {

    /** registerParts register (ActionParts include) */
    List<Parts> getTargetsList();

    /** groupvertex polygonmodel ( null) */
    PolygonModel getPolygonModel();

    /** script (onRightClick/onRightDrag call ) */
    ScriptEngine getScript();

    /** PartsRenderer.hittedParts / hittedEntity update */
    default void setHoveredParts(Object entity, Parts part) {
    }
}
