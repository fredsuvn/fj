package space.sunqian.fj.reflect;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.OutParam;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.lang.Tuple2;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.collect.MapKit;

import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Utilities for {@link Type}.
 *
 * @author sunqian
 */
public final class TypeKit {

    /**
     * Returns {@code true} if the given type is a {@link Class}, {@code false} otherwise.
     *
     * @param type the given type
     * @return {@code true} if the given type is a {@link Class}, {@code false} otherwise
     */
    public static boolean isClass(@Nonnull Type type) {
        return type instanceof Class<?>;
    }

    /**
     * Returns {@code true} if the given type is a {@link ParameterizedType}, {@code false} otherwise.
     *
     * @param type the given type
     * @return {@code true} if the given type is a {@link ParameterizedType}, {@code false} otherwise
     */
    public static boolean isParameterized(@Nonnull Type type) {
        return type instanceof ParameterizedType;
    }

    /**
     * Returns {@code true} if the given type is a {@link WildcardType}, {@code false} otherwise.
     *
     * @param type the given type
     * @return {@code true} if the given type is a {@link WildcardType}, {@code false} otherwise
     */
    public static boolean isWildcard(@Nonnull Type type) {
        return type instanceof WildcardType;
    }

    /**
     * Returns {@code true} if the given type is a {@link TypeVariable}, {@code false} otherwise.
     *
     * @param type the given type
     * @return {@code true} if the given type is a {@link TypeVariable}, {@code false} otherwise
     */
    public static boolean isTypeVariable(@Nonnull Type type) {
        return type instanceof TypeVariable<?>;
    }

    /**
     * Returns {@code true} if the given type is a {@link GenericArrayType}, {@code false} otherwise.
     *
     * @param type the given type
     * @return {@code true} if the given type is a {@link GenericArrayType}, {@code false} otherwise
     */
    public static boolean isGenericArray(@Nonnull Type type) {
        return type instanceof GenericArrayType;
    }

    /**
     * Returns whether the given type is an array type (array {@link Class} or {@link GenericArrayType}).
     *
     * @param type the given type
     * @return whether the given type is an array type (array {@link Class} or {@link GenericArrayType})
     */
    public static boolean isArray(@Nonnull Type type) {
        if (isClass(type)) {
            return ((Class<?>) type).isArray();
        }
        return isGenericArray(type);
    }

    /**
     * Returns the wrapper type if the given type is primitive, else return the given type itself.
     *
     * @param type the given type
     * @return the wrapper type if the given type is primitive, else return the given type itself
     */
    public static @Nonnull Type wrapperType(@Nonnull Type type) {
        if (type instanceof Class<?>) {
            return ClassKit.wrapperClass((Class<?>) type);
        }
        return type;
    }

    /**
     * Returns the last name of the given type.
     * <p>
     * The last name is substring after last dot(.). For example: the last name of {@code java.lang.String} is
     * {@code String}. If the name of the given type does not contain any dot, returns the given type name itself.
     *
     * @param type the given type
     * @return the last name of given type
     */
    public static @Nonnull String getLastName(@Nonnull Type type) {
        String className = type.getTypeName();
        return getLastName(className);
    }

    /**
     * Returns the last name of the given type name.
     * <p>
     * The last name is substring after last dot(.). For example: the last name of {@code java.lang.String} is
     * {@code String}. If the given type name does not contain any dot, returns the given type name itself.
     *
     * @param typeName the given type name
     * @return the last name of given type name
     */
    public static @Nonnull String getLastName(@Nonnull String typeName) {
        return getLastNameAfterDot(typeName);
    }

    /**
     * Returns the last name of the given type.
     * <p>
     * If the {@code afterDollar} is {@code true} and the last index of dot is before the last index of dollar sign ($),
     * then returns the substring after last dollar sign ({@code $}). For example:
     * {@code getLastName("java.lang.String$Sub", true)} returns {@code Sub}.
     * <p>
     * If the {@code afterDollar} is {@code false}, then this method is equivalent to {@link #getLastName(Type)}. For
     * example: {@code getLastName("java.lang.String$Sub", false)} returns {@code String$Sub}.
     *
     * @param type        the given type
     * @param afterDollar whether to return the substring after last dollar sign ({@code $})
     * @return the last name of given type
     */
    public static @Nonnull String getLastName(@Nonnull Type type, boolean afterDollar) {
        return getLastName(type.getTypeName(), afterDollar);
    }

    /**
     * Returns the last name of the given type name.
     * <p>
     * If the {@code afterDollar} is {@code true} and the last index of dot is before the last index of dollar sign ($),
     * then returns the substring after last dollar sign ({@code $}). For example:
     * {@code getLastName("java.lang.String$Sub", true)} returns {@code Sub}.
     * <p>
     * If the {@code afterDollar} is {@code false}, then this method is equivalent to {@link #getLastName(String)}. For
     * example: {@code getLastName("java.lang.String$Sub", false)} returns {@code String$Sub}.
     *
     * @param typeName    the given type name
     * @param afterDollar whether to return the substring after last dollar sign ({@code $})
     * @return the last name of given type name
     */
    public static @Nonnull String getLastName(@Nonnull String typeName, boolean afterDollar) {
        return afterDollar ? getLastNameAfterDollar(typeName) : getLastNameAfterDot(typeName);
    }

    private static @Nonnull String getLastNameAfterDot(@Nonnull String typeName) {
        int index = typeName.lastIndexOf('.');
        return typeName.substring(index + 1);
    }

    private static @Nonnull String getLastNameAfterDollar(@Nonnull String typeName) {
        int dollarIndex = typeName.lastIndexOf('$');
        if (dollarIndex < 0) {
            return getLastNameAfterDot(typeName);
        }
        int index = typeName.lastIndexOf('.');
        if (dollarIndex < index) {
            return typeName.substring(index + 1);
        }
        return typeName.substring(dollarIndex + 1);
    }

    /**
     * Returns the raw class of the given type. The given type must be a {@link Class} or {@link ParameterizedType}.
     * This method returns the given type itself if it is a {@link Class}, or {@link ParameterizedType#getRawType()} if
     * it is a {@link ParameterizedType}. Returns {@code null} if the given type neither be {@link Class} nor
     * {@link ParameterizedType}, or the raw type is not a {@link Class}.
     *
     * @param type the given type
     * @return the raw class of given type, or {@code null} if the given type neither be {@link Class} nor
     * {@link ParameterizedType}, or the raw type is not a {@link Class}
     */
    public static @Nullable Class<?> getRawClass(@Nonnull Type type) {
        if (isClass(type)) {
            return (Class<?>) type;
        }
        if (isParameterized(type)) {
            Type rawType = ((ParameterizedType) type).getRawType();
            return isClass(rawType) ? (Class<?>) rawType : null;
        }
        return null;
    }

    /**
     * Returns the first upper bound type of the given wildcard type ({@code ? extends}). Note that if no upper bound is
     * explicitly declared, returns {@code Object.class}.
     *
     * @param type the given wildcard type
     * @return the first upper bound type of the given wildcard type
     */
    public static @Nonnull Type getUpperBound(@Nonnull WildcardType type) {
        Type[] upperBounds = type.getUpperBounds();
        if (!ArrayKit.isEmpty(upperBounds)) {
            return upperBounds[0];
        }
        return Object.class;
    }

    /**
     * Returns the first lower bound type of the given wildcard type ({@code ? super}). If given type has no lower
     * bound, returns {@code null}.
     *
     * @param type the given wildcard type
     * @return the first lower bound type of the given wildcard type or {@code null}
     */
    public static @Nullable Type getLowerBound(@Nonnull WildcardType type) {
        Type[] lowerBounds = type.getLowerBounds();
        if (!ArrayKit.isEmpty(lowerBounds)) {
            return lowerBounds[0];
        }
        return null;
    }

    /**
     * Returns the first bound type of the given type variable ({@code T extends}). Note that if no upper bound is
     * explicitly declared, returns {@code Object.class}.
     *
     * @param type the given type variable
     * @return the first upper bound type of the given type variable
     */
    public static @Nonnull Type getFirstBound(@Nonnull TypeVariable<?> type) {
        Type[] bounds = type.getBounds();
        if (!ArrayKit.isEmpty(bounds)) {
            return bounds[0];
        }
        return Object.class;
    }

    /**
     * Returns the component type of the given type if it is an array, {@code null} if it is not.
     *
     * @param type the given type
     * @return the component type of the given type if it is an array, {@code null} if it is not
     */
    public static @Nullable Type getComponentType(@Nonnull Type type) {
        if (isClass(type)) {
            return ((Class<?>) type).getComponentType();
        }
        if (isGenericArray(type)) {
            return ((GenericArrayType) type).getGenericComponentType();
        }
        return null;
    }

    /**
     * Returns the runtime class of the given type, may be {@code null} if fails. This method supports {@link Class},
     * {@link ParameterizedType}, {@link GenericArrayType} and {@link TypeVariable}.
     *
     * @param type the given type
     * @return the runtime class of the given type, may be {@code null} if fails
     */
    public static @Nullable Class<?> toRuntimeClass(@Nonnull Type type) {
        if (isClass(type)) {
            return (Class<?>) type;
        }
        if (isParameterized(type)) {
            ParameterizedType parameterizedType = (ParameterizedType) type;
            Type rawType = parameterizedType.getRawType();
            return toRuntimeClass(rawType);
        }
        if (isGenericArray(type)) {
            GenericArrayType arrayType = (GenericArrayType) type;
            Type componentType = arrayType.getGenericComponentType();
            @Nullable Class<?> componentClass = toRuntimeClass(componentType);
            if (componentClass == null) {
                return null;
            }
            return ClassKit.arrayClass(componentClass);
        }
        if (isTypeVariable(type)) {
            return toRuntimeClass(getFirstBound((TypeVariable<?>) type));
        }
        return null;
    }

    /**
     * Returns whether a type can be assigned by another type, it is {@link Type} version of
     * {@link Class#isAssignableFrom(Class)}, supporting {@link Class}, {@link ParameterizedType}, {@link WildcardType},
     * {@link TypeVariable} and {@link GenericArrayType}.
     * <p>
     * This method is equivalent to {@link #isAssignable(Type, Type, boolean)} with {@code rawCompatible} set to
     * {@code true}:
     * <pre>{@code
     * return isAssignable(assigned, assignee, true);
     * }</pre>
     *
     * @param assigned the type to be assigned
     * @param assignee the assignee type
     * @return whether a type can be assigned by another type
     */
    public static boolean isAssignable(@Nonnull Type assigned, @Nonnull Type assignee) {
        return isAssignable(assigned, assignee, true);
    }

    /**
     * Returns whether a type can be assigned by another type in compatibility, it is {@link Type} version of
     * {@link Class#isAssignableFrom(Class)}, supporting {@link Class}, {@link ParameterizedType}, {@link WildcardType},
     * {@link TypeVariable} and {@link GenericArrayType}.
     * <p>
     * This method doesn't support assign a generic declaration from its raw type, it is equivalent to
     * {@link #isAssignable(Type, Type, boolean)} with {@code rawCompatible} set to {@code false}:
     * <pre>{@code
     * return isAssignable(assigned, assignee, false);
     * }</pre>
     *
     * @param assigned the type to be assigned
     * @param assignee the assignee type
     * @return whether a type can be assigned by another type
     */
    public static boolean isCompatible(@Nonnull Type assigned, @Nonnull Type assignee) {
        return isAssignable(assigned, assignee, false);
    }

    /**
     * Returns whether a type can be assigned by another type, it is {@link Type} version of
     * {@link Class#isAssignableFrom(Class)}, supporting {@link Class}, {@link ParameterizedType}, {@link WildcardType},
     * {@link TypeVariable} and {@link GenericArrayType}.
     * <p>
     * The parameter {@code rawCompatible} specifies if it is compatible to assign a generic declaration from its raw
     * type, for example:
     * <pre>{@code
     * ArrayList list = new ArrayList();
     * List<String> strList = list;
     * }</pre>
     * Note that the above code is legal and can be compiled successfully (because it needs to be compatible with the
     * old version codes which is {@code <= 1.5}). Setting {@code rawCompatible} to {@code false} will disable this
     * feature.
     *
     * @param assigned      the type to be assigned
     * @param assignee      the assignee type
     * @param rawCompatible whether it is compatible to assign a generic declaration from its raw type
     * @return whether a type can be assigned by another type
     */
    public static boolean isAssignable(@Nonnull Type assigned, @Nonnull Type assignee, boolean rawCompatible) {
        return TypeAssigner.isAssignable(assigned, assignee, rawCompatible);
    }

    /**
     * Resolves and returns the actual type arguments of the given type, based on the type parameters of the specified
     * base type, in order of those type parameters.
     * <p>
     * For example, here is a base type: {@code interface Base<A, B, C>}, and a subtype to be resolved:
     * {@code class Sub implements Base<String, Integer, Long>}. The result of the
     * {@code resolveActualTypeArguments(subtype, base)} will be the list of:
     * {@code [String.class, Integer.class, Long.class]}.
     * <p>
     * The given type to be resolved must be a {@link Class}, {@link ParameterizedType} or array. If it is a
     * {@link Class}, it must be a sub or same type of the base type; if it is a {@link ParameterizedType}, its raw type
     * must be a sub or same type of the base type; if it is an array, the base type must also be an array, and this
     * method calls itself with their component types.
     * <p>
     * Note this method does not guarantee that all type parameters can be resolved, and unresolved type parameters will
     * be directly returned to the list at the corresponding index.
     *
     * @param type     the given type to be resolved
     * @param baseType the specified base type
     * @return the actual type arguments of the given type, based on the type parameters of the specified base type, in
     * order of those type parameters, may return {@code null} if the given type cannot be resolved
     */
    @CachedResult
    public static @Nullable @Immutable List<@Nonnull Type> getActualTypeArguments(
        @Nonnull Type type, @Nonnull Class<?> baseType
    ) {
        Tuple2<Type, Class<?>> key = Tuple2.of(type, baseType);
        return ActualTypeArgumentsCache.get(key, k -> {
            Type t = k.get0();
            Class<?> bt = k.get1();
            return getActualTypeArguments0(t, bt);
        });
    }

    private static @Nullable @Immutable List<@Nonnull Type> getActualTypeArguments0(
        @Nonnull Type type, @Nonnull Class<?> baseType
    ) {
        if (baseType.isArray()) {
            Type componentType = TypeKit.getComponentType(type);
            if (componentType == null) {
                return null;
            }
            return getActualTypeArguments(componentType, baseType.getComponentType());
        }
        @Nullable Class<?> cls = TypeKit.toRuntimeClass(type);
        if (cls == null) {
            return null;
        }
        if (!baseType.isAssignableFrom(cls)) {
            return null;
        }
        TypeVariable<?>[] typeParameters = baseType.getTypeParameters();
        if (ArrayKit.isEmpty(typeParameters)) {
            return Collections.emptyList();
        }
        Map<TypeVariable<?>, Type> typeArguments = typeParametersMapping(type);
        Stream<Type> stream = Fj.stream(typeParameters)
            .map(typeVariable -> {
                Type actualType = MapKit.resolveChain(typeArguments, typeVariable);
                return Fj.nonnull(actualType, typeVariable);
            });
        @SuppressWarnings({"SimplifyStreamApiCallChains", "FuseStreamOperations"})
        List<Type> list = stream.collect(Collectors.toList());
        return Collections.unmodifiableList(list);
    }

    /**
     * Resolves and returns the actual type arguments of the given type, based on the type parameters of the specified
     * base type, in order of those type parameters.
     * <p>
     * For example, here is a base type: {@code interface Base<A, B, C>}, and a subtype to be resolved:
     * {@code class Sub implements Base<String, Integer, Long>}. The result of the
     * {@code resolveActualTypeArguments(subtype, base)} will be the list of:
     * {@code [String.class, Integer.class, Long.class]}.
     * <p>
     * The given type to be resolved must be a {@link Class}, {@link ParameterizedType} or array. If it is a
     * {@link Class}, it must be a sub or same type of the base type; if it is a {@link ParameterizedType}, its raw type
     * must be a sub or same type of the base type; if it is an array, the base type must also be an array, and this
     * method calls itself with their component types.
     * <p>
     * Note this method does not guarantee that all type parameters can be resolved, and unresolved type parameters will
     * be directly returned to the list at the corresponding index.
     *
     * @param type     the given type to be resolved
     * @param baseType the specified base type
     * @return the actual type arguments of the given type, based on the type parameters of the specified base type, in
     * order of those type parameters
     * @throws ReflectionException if the given type cannot be resolved
     */
    @CachedResult
    public static @Nonnull @Immutable List<@Nonnull Type> resolveActualTypeArguments(
        @Nonnull Type type, @Nonnull Class<?> baseType
    ) throws ReflectionException {
        List<Type> ret = getActualTypeArguments(type, baseType);
        if (ret == null) {
            throw new ReflectionException(
                "Resolving actual type arguments failed for [" + type + "] with base type [" + baseType + "]."
            );
        }
        return ret;
    }

    /**
     * Returns an immutable map contains the mapping of type parameters for the given type, the key is type parameter,
     * and the value is the actual type argument or inherited type parameter. For example, these types:
     * <pre>{@code
     * class X extends Y<Integer, Long>
     * class Y<K, V> implements Z<Float, Double, V>
     * interface Z<T, U, R>
     * }</pre>
     * <p>
     * The result of {@code resolveTypeParameterMapping(X.class)} will be:
     * <pre>{@code
     * T -> Float
     * U -> Double
     * R -> V
     * K -> Integer
     * V -> Long
     * }</pre>
     *
     * @param type the given type
     * @return an immutable map contains the mapping of type parameters for the given type
     */
    @CachedResult
    public static @Nonnull @Immutable Map<@Nonnull TypeVariable<?>, @Nonnull Type> typeParametersMapping(
        @Nonnull Type type
    ) {
        return TypeParametersMappingCache.get(type, TypeKit::typeParametersMapping0);
    }

    private static @Nonnull @Immutable Map<@Nonnull TypeVariable<?>, @Nonnull Type> typeParametersMapping0(
        @Nonnull Type type
    ) {
        Map<TypeVariable<?>, Type> result = new HashMap<>();
        typeParametersMapping(type, result);
        return Collections.unmodifiableMap(result);
    }

    private static void typeParametersMapping(
        @Nonnull Type type,
        @Nonnull @OutParam Map<@Nonnull TypeVariable<?>, @Nonnull Type> mapping
    ) {
        if (TypeKit.isClass(type)) {
            Class<?> cur = (Class<?>) type;
            while (cur != null) {
                @Nullable Type superclass = cur.getGenericSuperclass();
                if (superclass != null) {
                    mapTypeVariables(superclass, mapping);
                }
                Type[] interfaces = cur.getGenericInterfaces();
                mapTypeVariables(interfaces, mapping);
                cur = cur.getSuperclass();
            }
        }
        if (TypeKit.isParameterized(type)) {
            mapTypeVariables(type, mapping);
            typeParametersMapping(((ParameterizedType) type).getRawType(), mapping);
        }
    }

    private static void mapTypeVariables(
        @Nonnull Type @Nonnull [] interfaces,
        @Nonnull @OutParam Map<@Nonnull TypeVariable<?>, @Nonnull Type> mapping
    ) {
        if (ArrayKit.isEmpty(interfaces)) {
            return;
        }
        for (Type anInterface : interfaces) {
            mapTypeVariables(anInterface, mapping);
            Class<?> rawClass = TypeKit.getRawClass(anInterface);
            if (rawClass == null) {
                continue;
            }
            mapTypeVariables(rawClass.getGenericInterfaces(), mapping);
        }
    }

    private static void mapTypeVariables(
        @Nonnull Type type,
        @Nonnull @OutParam Map<@Nonnull TypeVariable<?>, @Nonnull Type> mapping
    ) {
        if (!TypeKit.isParameterized(type)) {
            return;
        }
        ParameterizedType parameterizedType = (ParameterizedType) type;
        Type[] typeArguments = parameterizedType.getActualTypeArguments();
        Class<?> rawClass = TypeKit.getRawClass(parameterizedType);
        if (rawClass == null) {
            return;
        }
        TypeVariable<?>[] typeParameters = rawClass.getTypeParameters();
        for (int i = 0; i < typeParameters.length; i++) {
            TypeVariable<?> typeParameter = typeParameters[i];
            Type typeArgument = typeArguments[i];
            mapping.put(typeParameter, typeArgument);
        }
    }

    /**
     * Resolves the given type using the given mapping. A type found in the mapping is replaced by its mapped type, and
     * the mapped type is resolved recursively; a type not found in the mapping is resolved recursively through its
     * structure. If nothing is replaced, the original type is returned.
     * <p>
     * This method supports resolving {@link Class}, {@link TypeVariable}, {@link ParameterizedType},
     * {@link WildcardType} and {@link GenericArrayType}.
     *
     * @param type    the given type to be resolved
     * @param mapping the mapping from types to replacement types
     * @return the resolved type
     * @throws ReflectionException if an error occurs during resolving
     */
    public static @Nonnull Type resolveType(
        @Nonnull Type type,
        @Nonnull Map<? extends @Nonnull Type, ? extends @Nonnull Type> mapping
    ) throws ReflectionException {
        return resolveType(type, mapping::get);
    }

    /**
     * Resolves the given type using the given mapper. The mapper is applied to each type; a non-{@code null} result
     * which is not equal to the original type is used as the replacement and is resolved recursively. If the mapper
     * returns {@code null} or an equal type, the type is resolved recursively through its structure. If nothing is
     * replaced, the original type is returned.
     * <p>
     * For example, for a type: {@code Map<String, Integer>}, with a mapper mapping {@code Integer.class} to
     * {@code Long.class}, the result is: {@code Map<String, Long>}. For a mapping {@code T -> List<U>} and
     * {@code U -> String}, the type {@code T} is resolved to {@code List<String>}. Cycles in the mapping are detected
     * and the unresolved type is preserved.
     * <p>
     * This method supports resolving {@link Class}, {@link TypeVariable}, {@link ParameterizedType},
     * {@link WildcardType} and {@link GenericArrayType}.
     *
     * @param type   the given type to be resolved
     * @param mapper the mapper to provide replacement types
     * @return the resolved type
     * @throws ReflectionException if an error occurs during resolving
     */
    public static @Nonnull Type resolveType(
        @Nonnull Type type,
        @Nonnull Function<? super @Nonnull Type, ? extends @Nullable Type> mapper
    ) throws ReflectionException {
        return resolveType(type, mapper, new HashSet<>());
    }

    private static @Nonnull Type resolveType(
        @Nonnull Type type,
        @Nonnull Function<? super @Nonnull Type, ? extends @Nullable Type> mapper,
        @Nonnull Set<@Nonnull Type> resolving
    ) throws ReflectionException {
        @Nullable Type mapped = mapper.apply(type);
        if (mapped != null && !Objects.equals(type, mapped)) {
            if (!resolving.add(type)) {
                return type;
            }
            try {
                return resolveType(mapped, mapper, resolving);
            } finally {
                resolving.remove(type);
            }
        }
        if (TypeKit.isParameterized(type)) {
            return resolveType((ParameterizedType) type, mapper, resolving);
        }
        if (TypeKit.isWildcard(type)) {
            return resolveType((WildcardType) type, mapper, resolving);
        }
        if (TypeKit.isGenericArray(type)) {
            return resolveType((GenericArrayType) type, mapper, resolving);
        }
        return type;
    }

    private static @Nonnull Type resolveType(
        @Nonnull ParameterizedType type,
        @Nonnull Function<? super @Nonnull Type, ? extends @Nullable Type> mapper,
        @Nonnull Set<@Nonnull Type> resolving
    ) throws ReflectionException {
        boolean matched = false;
        Type rawType = type.getRawType();
        Type newRawType = resolveType(rawType, mapper, resolving);
        if (!TypeKit.isClass(newRawType)) {
            throw new ReflectionException("Unsupported raw type: " + newRawType + ".");
        }
        if (!Objects.equals(rawType, newRawType)) {
            matched = true;
        }
        @Nullable Type ownerType = type.getOwnerType();
        Type newOwnerType = null;
        if (ownerType != null) {
            newOwnerType = resolveType(ownerType, mapper, resolving);
            if (!Objects.equals(ownerType, newOwnerType)) {
                matched = true;
            }
        }
        Type[] actualTypeArguments = type.getActualTypeArguments();
        Type[] resolvedTypeArguments = new Type[actualTypeArguments.length];
        for (int i = 0; i < actualTypeArguments.length; i++) {
            Type actualTypeArgument = actualTypeArguments[i];
            Type newActualTypeArgument = resolveType(actualTypeArgument, mapper, resolving);
            resolvedTypeArguments[i] = newActualTypeArgument;
            if (!Objects.equals(actualTypeArgument, newActualTypeArgument)) {
                matched = true;
            }
        }
        if (matched) {
            return TypeKit.parameterizedType((Class<?>) newRawType, resolvedTypeArguments, newOwnerType);
        } else {
            return type;
        }
    }

    private static @Nonnull Type resolveType(
        @Nonnull WildcardType type,
        @Nonnull Function<? super @Nonnull Type, ? extends @Nullable Type> mapper,
        @Nonnull Set<@Nonnull Type> resolving
    ) throws ReflectionException {
        boolean matched = false;
        Type[] upperBounds = type.getUpperBounds();
        Type[] resolvedUpperBounds = new Type[upperBounds.length];
        for (int i = 0; i < upperBounds.length; i++) {
            Type upperBound = upperBounds[i];
            Type newUpperBound = resolveType(upperBound, mapper, resolving);
            resolvedUpperBounds[i] = newUpperBound;
            if (!Objects.equals(upperBound, newUpperBound)) {
                matched = true;
            }
        }
        Type[] lowerBounds = type.getLowerBounds();
        Type[] resolvedLowerBounds = new Type[lowerBounds.length];
        for (int i = 0; i < lowerBounds.length; i++) {
            Type lowerBound = lowerBounds[i];
            Type newLowerBound = resolveType(lowerBound, mapper, resolving);
            resolvedLowerBounds[i] = newLowerBound;
            if (!Objects.equals(lowerBound, newLowerBound)) {
                matched = true;
            }
        }
        if (matched) {
            return TypeKit.wildcardType(resolvedUpperBounds, resolvedLowerBounds);
        } else {
            return type;
        }
    }

    private static @Nonnull Type resolveType(
        @Nonnull GenericArrayType type,
        @Nonnull Function<? super @Nonnull Type, ? extends @Nullable Type> mapper,
        @Nonnull Set<@Nonnull Type> resolving
    ) throws ReflectionException {
        boolean matched = false;
        Type componentType = type.getGenericComponentType();
        Type newComponentType = resolveType(componentType, mapper, resolving);
        if (!Objects.equals(componentType, newComponentType)) {
            matched = true;
        }
        if (matched) {
            return TypeKit.arrayType(newComponentType);
        } else {
            return type;
        }
    }

    /**
     * Returns a new {@link ParameterizedType} with the specified raw type and actual type arguments.
     *
     * @param rawType             the raw type
     * @param actualTypeArguments the actual type arguments
     * @return a new {@link ParameterizedType} with the specified raw type and actual type arguments
     */
    public static @Nonnull ParameterizedType parameterizedType(
        @Nonnull Class<?> rawType,
        @Nonnull Type @Nonnull @RetainedParam [] actualTypeArguments
    ) {
        return parameterizedType(rawType, actualTypeArguments, null);
    }

    /**
     * Returns a new {@link ParameterizedType} with the specified raw type, actual type arguments and owner type. The
     * owner type may be {@code null}, and if it is {@code null}, the owner type will be the result of
     * {@link Class#getDeclaringClass()}.
     *
     * @param rawType             the raw type
     * @param actualTypeArguments the actual type arguments
     * @param ownerType           the owner type
     * @return a new {@link ParameterizedType} with the specified raw type, actual type arguments and owner type
     */
    public static @Nonnull ParameterizedType parameterizedType(
        @Nonnull Class<?> rawType,
        @Nonnull Type @Nonnull @RetainedParam [] actualTypeArguments,
        @Nullable @RetainedParam Type ownerType
    ) {
        return new ParameterizedTypeImpl(rawType, actualTypeArguments, ownerType);
    }

    /**
     * Returns a new {@link WildcardType} with the specified upper bound ({@code ? extends}).
     *
     * @param upperBound the upper bound
     * @return a new {@link WildcardType} with the specified upper bound ({@code ? extends})
     */
    public static @Nonnull WildcardType upperWildcard(@Nonnull @RetainedParam Type upperBound) {
        return new WildcardTypeImpl(Fj.array(upperBound), WildcardTypeImpl.EMPTY_BOUNDS);
    }

    /**
     * Returns a new {@link WildcardType} with the specified lower bound ({@code ? super}).
     *
     * @param lowerBound the lower bound
     * @return a new {@link WildcardType} with the specified lower bound ({@code ? super})
     */
    public static @Nonnull WildcardType lowerWildcard(@Nonnull @RetainedParam Type lowerBound) {
        return new WildcardTypeImpl(WildcardTypeImpl.OBJECT_BOUND, Fj.array(lowerBound));
    }

    /**
     * Returns a singleton {@link WildcardType} that represents {@code ?}.
     *
     * @return a singleton {@link WildcardType} that represents {@code ?}
     */
    public static @Nonnull WildcardType anyWildcard() {
        return WildcardTypeImpl.QUESTION_MARK;
    }

    /**
     * Returns a new {@link WildcardType} with the specified upper bounds and lower bounds.
     *
     * @param upperBounds the upper bounds
     * @param lowerBounds the lower bounds
     * @return a new {@link WildcardType} with the specified upper bounds and lower bounds
     */
    public static @Nonnull WildcardType wildcardType(
        @Nonnull Type @Nonnull @RetainedParam [] upperBounds,
        @Nonnull Type @Nonnull @RetainedParam [] lowerBounds
    ) {
        return new WildcardTypeImpl(upperBounds, lowerBounds);
    }

    /**
     * Returns a new {@link GenericArrayType} with the specified component type.
     *
     * @param componentType the component type
     * @return a new {@link GenericArrayType} with the specified component type
     */
    public static @Nonnull GenericArrayType arrayType(@Nonnull @RetainedParam Type componentType) {
        return new GenericArrayTypeImpl(componentType);
    }

    private TypeKit() {
    }
}
