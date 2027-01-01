package com.portofino.realtrainmodunofficial.script;

import com.portofino.realtrainmodunofficial.script.legacy.LegacyGroovy;
import jdk.dynalink.beans.StaticClass;
import org.codehaus.groovy.ast.ClassCodeExpressionTransformer;
import org.codehaus.groovy.ast.ClassHelper;
import org.codehaus.groovy.ast.ClassNode;
import org.codehaus.groovy.ast.FieldNode;
import org.codehaus.groovy.ast.MethodNode;
import org.codehaus.groovy.ast.Parameter;
import org.codehaus.groovy.ast.expr.ArgumentListExpression;
import org.codehaus.groovy.ast.expr.ArrayExpression;
import org.codehaus.groovy.ast.expr.BinaryExpression;
import org.codehaus.groovy.ast.expr.CastExpression;
import org.codehaus.groovy.ast.expr.ClassExpression;
import org.codehaus.groovy.ast.expr.ClosureExpression;
import org.codehaus.groovy.ast.expr.ConstantExpression;
import org.codehaus.groovy.ast.expr.ConstructorCallExpression;
import org.codehaus.groovy.ast.expr.DeclarationExpression;
import org.codehaus.groovy.ast.expr.Expression;
import org.codehaus.groovy.ast.expr.MethodCallExpression;
import org.codehaus.groovy.ast.expr.PropertyExpression;
import org.codehaus.groovy.ast.expr.StaticMethodCallExpression;
import org.codehaus.groovy.ast.expr.TupleExpression;
import org.codehaus.groovy.ast.expr.VariableExpression;
import org.codehaus.groovy.ast.stmt.ForStatement;
import org.codehaus.groovy.classgen.GeneratorContext;
import org.codehaus.groovy.classgen.VariableScopeVisitor;
import org.codehaus.groovy.control.ClassNodeResolver;
import org.codehaus.groovy.control.CompilationUnit;
import org.codehaus.groovy.control.CompilePhase;
import org.codehaus.groovy.control.SourceUnit;
import org.codehaus.groovy.control.customizers.CompilationCustomizer;
import org.codehaus.groovy.syntax.Types;

import java.util.ArrayList;
import java.util.List;

/** Groovy の旧クラス名と旧メソッド名を LegacyGroovy の呼び出しに書き換える */
final class GroovyNames extends CompilationCustomizer {
    private static final ClassNode HELPER = ClassHelper.make(LegacyGroovy.class);
    private static final String FQN = "rtmu.fqn";

    GroovyNames() {
        super(CompilePhase.SEMANTIC_ANALYSIS);
    }

    /** JS と同じ表で名前を引く */
    static final class Resolver extends ClassNodeResolver {
        @Override
        public LookupResult findClassNode(String name, CompilationUnit unit) {
            Object type = name.indexOf('.') < 0 || name.startsWith("java") || name.startsWith("groovy") ? null : LegacyScope.resolve(name);
            if (type == null) {
                return super.findClassNode(name, unit);
            }
            ClassNode node = type instanceof StaticClass statics
                ? new ClassNode(statics.getRepresentedClass()) : new ClassNode(name, java.lang.reflect.Modifier.PUBLIC, ClassHelper.OBJECT_TYPE);
            node.putNodeMetaData(FQN, name);
            return new LookupResult(null, node);
        }
    }

    private static String fqn(ClassNode type) {
        return type == null ? null : type.redirect().getNodeMetaData(FQN);
    }

    /** 旧クラスの型指定は外す (中身は包んだ物のことがある) */
    private static ClassNode erase(ClassNode type) {
        if (type != null && type.isArray()) {
            ClassNode component = erase(type.getComponentType());
            return component == type.getComponentType() ? type : component.makeArray();
        }
        return fqn(type) == null ? type : ClassHelper.dynamicType();
    }

    private static void erase(Parameter[] parameters) {
        if (parameters != null) {
            for (Parameter parameter : parameters) {
                parameter.setType(erase(parameter.getType()));
            }
        }
    }

    @Override
    public void call(SourceUnit source, GeneratorContext context, ClassNode owner) {
        for (MethodNode method : owner.getMethods()) {
            // 親クラスの上書きは型を残す
            if (fqn(owner.getSuperClass()) == null) {
                erase(method.getParameters());
                method.setReturnType(erase(method.getReturnType()));
            }
        }
        owner.getDeclaredConstructors().forEach(constructor -> erase(constructor.getParameters()));
        for (FieldNode field : owner.getFields()) {
            field.setType(erase(field.getType()));
        }
        new Rewriter(source).visitClass(owner);
        // 差し替えた変数を結び直す
        new VariableScopeVisitor(source, true).visitClass(owner);
    }

    private static final class Rewriter extends ClassCodeExpressionTransformer {
        private final SourceUnit source;

        Rewriter(SourceUnit source) {
            this.source = source;
        }

        @Override
        protected SourceUnit getSourceUnit() {
            return this.source;
        }

        @Override
        public void visitForLoop(ForStatement loop) {
            erase(new Parameter[]{loop.getVariable()});
            super.visitForLoop(loop);
        }

        @Override
        public Expression transform(Expression expression) {
            Expression result = this.rewrite(expression);
            if (result != null && result != expression) {
                result.setSourcePosition(expression);
            }
            return result;
        }

        private Expression rewrite(Expression expression) {
            return switch (expression) {
                case null -> null;
                case ClosureExpression closure -> {
                    erase(closure.getParameters());
                    closure.getCode().visit(this);
                    yield closure;
                }
                case ClassExpression type when fqn(type.getType()) != null -> call("type", name(type.getType()));
                case ConstructorCallExpression created when !created.isSpecialCall() && !created.isUsingAnonymousInnerClass()
                    && fqn(created.getType()) != null -> call("create", name(created.getType()), this.array(created.getArguments()));
                case CastExpression cast when fqn(cast.getType()) != null -> this.transform(cast.getExpression());
                case DeclarationExpression declaration -> {
                    declaration.setLeftExpression(untyped(declaration.getLeftExpression()));
                    declaration.setRightExpression(this.transform(declaration.getRightExpression()));
                    yield declaration;
                }
                case BinaryExpression binary when (binary.getOperation().getType() == Types.KEYWORD_INSTANCEOF
                    || binary.getOperation().getType() == Types.COMPARE_NOT_INSTANCEOF) && fqn(binary.getRightExpression().getType()) != null -> {
                    Expression test = call("isInstance", this.transform(binary.getLeftExpression()), name(binary.getRightExpression().getType()));
                    yield binary.getOperation().getType() == Types.KEYWORD_INSTANCEOF ? test
                        : new org.codehaus.groovy.ast.expr.NotExpression(test);
                }
                case MethodCallExpression called -> this.method(called);
                case PropertyExpression property when property.getClass() == PropertyExpression.class -> {
                    Expression object = this.receiver(property.getObjectExpression(), property.isSpreadSafe());
                    PropertyExpression copy = new PropertyExpression(object, this.transform(property.getProperty()), property.isSafe());
                    copy.setSpreadSafe(property.isSpreadSafe());
                    copy.setStatic(property.isStatic());
                    copy.setImplicitThis(property.isImplicitThis());
                    yield copy;
                }
                default -> expression.transformExpression(this);
            };
        }

        /** 旧クラスの型を外した宣言 */
        private static Expression untyped(Expression left) {
            if (left instanceof TupleExpression tuple) {
                tuple.getExpressions().replaceAll(Rewriter::untyped);
            } else if (left instanceof VariableExpression variable && fqn(variable.getOriginType()) != null) {
                VariableExpression plain = new VariableExpression(variable.getName());
                plain.setSourcePosition(variable);
                plain.setModifiers(variable.getModifiers());
                return plain;
            }
            return left;
        }

        private Expression method(MethodCallExpression called) {
            Expression object = called.isImplicitThis() ? this.transform(called.getObjectExpression())
                : this.receiver(called.getObjectExpression(), called.isSpreadSafe());
            MethodCallExpression copy = new MethodCallExpression(object, this.transform(called.getMethod()), this.transform(called.getArguments()));
            copy.setSafe(called.isSafe());
            copy.setSpreadSafe(called.isSpreadSafe());
            copy.setImplicitThis(called.isImplicitThis());
            copy.setGenericsTypes(called.getGenericsTypes());
            return copy;
        }

        private Expression receiver(Expression object, boolean each) {
            Expression target = this.transform(object);
            boolean known = object instanceof ClassExpression || object instanceof ConstantExpression
                || object instanceof VariableExpression variable && (variable.isThisExpression() || variable.isSuperExpression());
            return known ? target : call(each ? "onEach" : "on", target);
        }

        private Expression array(Expression arguments) {
            List<Expression> values = new ArrayList<>();
            if (arguments instanceof TupleExpression tuple) {
                tuple.getExpressions().forEach(value -> values.add(this.transform(value)));
            } else {
                values.add(this.transform(arguments));
            }
            return new ArrayExpression(ClassHelper.OBJECT_TYPE, values);
        }

        private static Expression name(ClassNode type) {
            return new ConstantExpression(fqn(type));
        }

        private static Expression call(String method, Expression... arguments) {
            return new StaticMethodCallExpression(HELPER, method, new ArgumentListExpression(arguments));
        }
    }
}
