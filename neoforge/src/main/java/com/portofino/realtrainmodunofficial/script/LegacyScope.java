package com.portofino.realtrainmodunofficial.script;

import com.portofino.realtrainmodunofficial.script.legacy.LegacyType;
import jdk.dynalink.beans.StaticClass;
import org.openjdk.nashorn.api.scripting.AbstractJSObject;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** スクリプトの名前解決 (importPackage など) */
public final class LegacyScope {
    /** 見つからなかった */
    private static final Object NONE = new Object();
    private static final Map<String, Object> CLASSES = new ConcurrentHashMap<>();
    private static final Map<String, PackageNode> PACKAGES = new ConcurrentHashMap<>();
    /** importClass 用の本家の名前 */
    private static final Map<String, String> LEGACY_SIMPLE_NAMES = new ConcurrentHashMap<>();

    /** __rtm はこのスコープ */
    public static final String BOOTSTRAP = """
        load('nashorn:mozilla_compat.js');
        (function (global, scope) {
          function define(name, value) {
            Object.defineProperty(global, name, {value: value, writable: true, configurable: true, enumerable: false});
          }
          define('__noSuchProperty__', function (name) {
            'use strict';
            var found = scope.find(name);
            if (found !== null) {
              define(name, found);
              return found;
            }
            // 変数としての参照だけ this が無い。typeof と this.xxx は undefined
            if (this === undefined) { throw new ReferenceError(name + ' is not defined'); }
            return undefined;
          });
          define('importPackage', function () {
            for (var i = 0; i < arguments.length; i++) { scope.importPackage(String(arguments[i])); }
          });
          define('importClass', function () {
            for (var i = 0; i < arguments.length; i++) { define(scope.simpleName(arguments[i]), arguments[i]); }
          });
          define('Packages', scope.root(''));
          ['jp', 'net', 'org', 'cpw'].forEach(function (name) { define(name, scope.root(name)); });
          define('RTMX_COMPAT_TARGETS', {});
          var type = Java.type;
          Java.type = function (name) {
            var found = scope.type(name);
            return found === null ? type(name) : found;
          };
        })(this, __rtm);
        """;

    private final Set<String> imports = new LinkedHashSet<>();

    /** import → 既定の名前の順 */
    public Object find(String name) {
        for (String imported : this.imports) {
            Object found = resolve(imported + '.' + name);
            if (found != null) {
                return found;
            }
        }
        String fqn = LegacyClassNames.BY_SIMPLE_NAME.get(name);
        return fqn == null ? null : resolve(fqn);
    }

    public void importPackage(String description) {
        String name = description.startsWith("[JavaPackage ")
            ? description.substring("[JavaPackage ".length(), description.length() - 1) : description;
        // クラスを importPackage しても何も起きない (本家)
        this.imports.add(name);
    }

    public Object root(String name) {
        return packageNode(name);
    }

    public Object type(String fqn) {
        return resolve(fqn);
    }

    public String simpleName(Object type) {
        if (type instanceof StaticClass staticClass) {
            Class<?> clazz = staticClass.getRepresentedClass();
            return LEGACY_SIMPLE_NAMES.getOrDefault(clazz.getName(), clazz.getSimpleName());
        }
        if (type instanceof LegacyType legacy) {
            return legacy.simpleName();
        }
        if (type instanceof LegacyTileType tile) {
            return tile.simpleName();
        }
        return String.valueOf(type);
    }

    private static PackageNode packageNode(String name) {
        return PACKAGES.computeIfAbsent(name, PackageNode::new);
    }

    /** 無ければ null */
    public static Object resolve(String fqn) {
        Object found = CLASSES.get(fqn);
        if (found == null) {
            found = load(fqn);
            CLASSES.put(fqn, found);
        }
        return found == NONE ? null : found;
    }

    private static Object load(String fqn) {
        LegacyTileType tile = LegacyTileType.find(fqn);
        if (tile != null) {
            return tile;
        }
        Object minecraft = LegacyType.find(fqn);
        if (minecraft != null) {
            if (minecraft instanceof StaticClass type) {
                LEGACY_SIMPLE_NAMES.putIfAbsent(type.getRepresentedClass().getName(), fqn.substring(fqn.lastIndexOf('.') + 1));
            }
            return minecraft;
        }
        String actual = LegacyClassNames.actual(fqn);
        try {
            Class<?> clazz = Class.forName(actual, false, LegacyScope.class.getClassLoader());
            if (!actual.equals(fqn)) {
                LEGACY_SIMPLE_NAMES.putIfAbsent(actual, fqn.substring(fqn.lastIndexOf('.') + 1));
            }
            return StaticClass.forClass(clazz);
        } catch (ClassNotFoundException | LinkageError | RuntimeException e) {
            // サーバーで画面側のクラスを読むと例外になる
            return NONE;
        }
    }

    /** Packages.xxx.yyy の途中 */
    private static final class PackageNode extends AbstractJSObject {
        private final String name;

        PackageNode(String name) {
            this.name = name;
        }

        @Override
        public Object getMember(String member) {
            String fqn = this.name.isEmpty() ? member : this.name + '.' + member;
            Object type = resolve(fqn);
            return type != null ? type : packageNode(fqn);
        }

        @Override
        public boolean hasMember(String member) {
            return true;
        }

        @Override
        public Object getDefaultValue(Class<?> hint) {
            return this.toString();
        }

        @Override
        public String toString() {
            return "[JavaPackage " + this.name + "]";
        }
    }
}
