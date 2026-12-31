package com.portofino.realtrainmodunofficial.script;

import java.util.*;
import java.util.function.Function;
import java.util.regex.*;
import javax.script.ScriptEngine;

/** //include を実行時に展開 */
public final class LegacyExecutionIncludes {
    public record Prepared(String source,String binding,Map<String,String> fragments,long expandedCharacters) {
        public void bind(ScriptEngine engine) {if(binding!=null)engine.put(binding,fragments);}
    }
    private LegacyExecutionIncludes() {}
    public static Prepared prepare(String source,String path,Function<String,byte[]> loader,String prelude) {
        String literal=PackScriptSource.prepare(source,path,loader);
        return new Prepared(prelude+literal,null,Map.of(),literal.length());
    }
}
