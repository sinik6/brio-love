// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'encrypted_database.dart';

// ignore_for_file: type=lint
class $LocalUsersTable extends LocalUsers
    with TableInfo<$LocalUsersTable, LocalUser> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $LocalUsersTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _nomeMeta = const VerificationMeta('nome');
  @override
  late final GeneratedColumn<String> nome = GeneratedColumn<String>(
    'nome',
    aliasedName,
    false,
    additionalChecks: GeneratedColumn.checkTextLength(
      minTextLength: 1,
      maxTextLength: 120,
    ),
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _emailMeta = const VerificationMeta('email');
  @override
  late final GeneratedColumn<String> email = GeneratedColumn<String>(
    'email',
    aliasedName,
    false,
    additionalChecks: GeneratedColumn.checkTextLength(
      minTextLength: 3,
      maxTextLength: 255,
    ),
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _nascimentoMeta = const VerificationMeta(
    'nascimento',
  );
  @override
  late final GeneratedColumn<DateTime> nascimento = GeneratedColumn<DateTime>(
    'nascimento',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _perfilMeta = const VerificationMeta('perfil');
  @override
  late final GeneratedColumn<String> perfil = GeneratedColumn<String>(
    'perfil',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _modoDiscretoMeta = const VerificationMeta(
    'modoDiscreto',
  );
  @override
  late final GeneratedColumn<bool> modoDiscreto = GeneratedColumn<bool>(
    'modo_discreto',
    aliasedName,
    false,
    type: DriftSqlType.bool,
    requiredDuringInsert: false,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'CHECK ("modo_discreto" IN (0, 1))',
    ),
    defaultValue: const Constant(true),
  );
  static const VerificationMeta _createdAtMeta = const VerificationMeta(
    'createdAt',
  );
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
    'created_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
    defaultValue: currentDateAndTime,
  );
  static const VerificationMeta _updatedAtMeta = const VerificationMeta(
    'updatedAt',
  );
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
    'updated_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
    defaultValue: currentDateAndTime,
  );
  static const VerificationMeta _deletedAtMeta = const VerificationMeta(
    'deletedAt',
  );
  @override
  late final GeneratedColumn<DateTime> deletedAt = GeneratedColumn<DateTime>(
    'deleted_at',
    aliasedName,
    true,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
  );
  @override
  List<GeneratedColumn> get $columns => [
    id,
    nome,
    email,
    nascimento,
    perfil,
    modoDiscreto,
    createdAt,
    updatedAt,
    deletedAt,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'local_users';
  @override
  VerificationContext validateIntegrity(
    Insertable<LocalUser> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('nome')) {
      context.handle(
        _nomeMeta,
        nome.isAcceptableOrUnknown(data['nome']!, _nomeMeta),
      );
    } else if (isInserting) {
      context.missing(_nomeMeta);
    }
    if (data.containsKey('email')) {
      context.handle(
        _emailMeta,
        email.isAcceptableOrUnknown(data['email']!, _emailMeta),
      );
    } else if (isInserting) {
      context.missing(_emailMeta);
    }
    if (data.containsKey('nascimento')) {
      context.handle(
        _nascimentoMeta,
        nascimento.isAcceptableOrUnknown(data['nascimento']!, _nascimentoMeta),
      );
    } else if (isInserting) {
      context.missing(_nascimentoMeta);
    }
    if (data.containsKey('perfil')) {
      context.handle(
        _perfilMeta,
        perfil.isAcceptableOrUnknown(data['perfil']!, _perfilMeta),
      );
    } else if (isInserting) {
      context.missing(_perfilMeta);
    }
    if (data.containsKey('modo_discreto')) {
      context.handle(
        _modoDiscretoMeta,
        modoDiscreto.isAcceptableOrUnknown(
          data['modo_discreto']!,
          _modoDiscretoMeta,
        ),
      );
    }
    if (data.containsKey('created_at')) {
      context.handle(
        _createdAtMeta,
        createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta),
      );
    }
    if (data.containsKey('updated_at')) {
      context.handle(
        _updatedAtMeta,
        updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta),
      );
    }
    if (data.containsKey('deleted_at')) {
      context.handle(
        _deletedAtMeta,
        deletedAt.isAcceptableOrUnknown(data['deleted_at']!, _deletedAtMeta),
      );
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  LocalUser map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return LocalUser(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      nome: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}nome'],
      )!,
      email: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}email'],
      )!,
      nascimento: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}nascimento'],
      )!,
      perfil: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}perfil'],
      )!,
      modoDiscreto: attachedDatabase.typeMapping.read(
        DriftSqlType.bool,
        data['${effectivePrefix}modo_discreto'],
      )!,
      createdAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}created_at'],
      )!,
      updatedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}updated_at'],
      )!,
      deletedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}deleted_at'],
      ),
    );
  }

  @override
  $LocalUsersTable createAlias(String alias) {
    return $LocalUsersTable(attachedDatabase, alias);
  }
}

class LocalUser extends DataClass implements Insertable<LocalUser> {
  final String id;
  final String nome;
  final String email;
  final DateTime nascimento;
  final String perfil;
  final bool modoDiscreto;
  final DateTime createdAt;
  final DateTime updatedAt;
  final DateTime? deletedAt;
  const LocalUser({
    required this.id,
    required this.nome,
    required this.email,
    required this.nascimento,
    required this.perfil,
    required this.modoDiscreto,
    required this.createdAt,
    required this.updatedAt,
    this.deletedAt,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['nome'] = Variable<String>(nome);
    map['email'] = Variable<String>(email);
    map['nascimento'] = Variable<DateTime>(nascimento);
    map['perfil'] = Variable<String>(perfil);
    map['modo_discreto'] = Variable<bool>(modoDiscreto);
    map['created_at'] = Variable<DateTime>(createdAt);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    if (!nullToAbsent || deletedAt != null) {
      map['deleted_at'] = Variable<DateTime>(deletedAt);
    }
    return map;
  }

  LocalUsersCompanion toCompanion(bool nullToAbsent) {
    return LocalUsersCompanion(
      id: Value(id),
      nome: Value(nome),
      email: Value(email),
      nascimento: Value(nascimento),
      perfil: Value(perfil),
      modoDiscreto: Value(modoDiscreto),
      createdAt: Value(createdAt),
      updatedAt: Value(updatedAt),
      deletedAt: deletedAt == null && nullToAbsent
          ? const Value.absent()
          : Value(deletedAt),
    );
  }

  factory LocalUser.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return LocalUser(
      id: serializer.fromJson<String>(json['id']),
      nome: serializer.fromJson<String>(json['nome']),
      email: serializer.fromJson<String>(json['email']),
      nascimento: serializer.fromJson<DateTime>(json['nascimento']),
      perfil: serializer.fromJson<String>(json['perfil']),
      modoDiscreto: serializer.fromJson<bool>(json['modoDiscreto']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
      deletedAt: serializer.fromJson<DateTime?>(json['deletedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'nome': serializer.toJson<String>(nome),
      'email': serializer.toJson<String>(email),
      'nascimento': serializer.toJson<DateTime>(nascimento),
      'perfil': serializer.toJson<String>(perfil),
      'modoDiscreto': serializer.toJson<bool>(modoDiscreto),
      'createdAt': serializer.toJson<DateTime>(createdAt),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
      'deletedAt': serializer.toJson<DateTime?>(deletedAt),
    };
  }

  LocalUser copyWith({
    String? id,
    String? nome,
    String? email,
    DateTime? nascimento,
    String? perfil,
    bool? modoDiscreto,
    DateTime? createdAt,
    DateTime? updatedAt,
    Value<DateTime?> deletedAt = const Value.absent(),
  }) => LocalUser(
    id: id ?? this.id,
    nome: nome ?? this.nome,
    email: email ?? this.email,
    nascimento: nascimento ?? this.nascimento,
    perfil: perfil ?? this.perfil,
    modoDiscreto: modoDiscreto ?? this.modoDiscreto,
    createdAt: createdAt ?? this.createdAt,
    updatedAt: updatedAt ?? this.updatedAt,
    deletedAt: deletedAt.present ? deletedAt.value : this.deletedAt,
  );
  LocalUser copyWithCompanion(LocalUsersCompanion data) {
    return LocalUser(
      id: data.id.present ? data.id.value : this.id,
      nome: data.nome.present ? data.nome.value : this.nome,
      email: data.email.present ? data.email.value : this.email,
      nascimento: data.nascimento.present
          ? data.nascimento.value
          : this.nascimento,
      perfil: data.perfil.present ? data.perfil.value : this.perfil,
      modoDiscreto: data.modoDiscreto.present
          ? data.modoDiscreto.value
          : this.modoDiscreto,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
      deletedAt: data.deletedAt.present ? data.deletedAt.value : this.deletedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('LocalUser(')
          ..write('id: $id, ')
          ..write('nome: $nome, ')
          ..write('email: $email, ')
          ..write('nascimento: $nascimento, ')
          ..write('perfil: $perfil, ')
          ..write('modoDiscreto: $modoDiscreto, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('deletedAt: $deletedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    id,
    nome,
    email,
    nascimento,
    perfil,
    modoDiscreto,
    createdAt,
    updatedAt,
    deletedAt,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is LocalUser &&
          other.id == this.id &&
          other.nome == this.nome &&
          other.email == this.email &&
          other.nascimento == this.nascimento &&
          other.perfil == this.perfil &&
          other.modoDiscreto == this.modoDiscreto &&
          other.createdAt == this.createdAt &&
          other.updatedAt == this.updatedAt &&
          other.deletedAt == this.deletedAt);
}

class LocalUsersCompanion extends UpdateCompanion<LocalUser> {
  final Value<String> id;
  final Value<String> nome;
  final Value<String> email;
  final Value<DateTime> nascimento;
  final Value<String> perfil;
  final Value<bool> modoDiscreto;
  final Value<DateTime> createdAt;
  final Value<DateTime> updatedAt;
  final Value<DateTime?> deletedAt;
  final Value<int> rowid;
  const LocalUsersCompanion({
    this.id = const Value.absent(),
    this.nome = const Value.absent(),
    this.email = const Value.absent(),
    this.nascimento = const Value.absent(),
    this.perfil = const Value.absent(),
    this.modoDiscreto = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.deletedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  LocalUsersCompanion.insert({
    required String id,
    required String nome,
    required String email,
    required DateTime nascimento,
    required String perfil,
    this.modoDiscreto = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.deletedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       nome = Value(nome),
       email = Value(email),
       nascimento = Value(nascimento),
       perfil = Value(perfil);
  static Insertable<LocalUser> custom({
    Expression<String>? id,
    Expression<String>? nome,
    Expression<String>? email,
    Expression<DateTime>? nascimento,
    Expression<String>? perfil,
    Expression<bool>? modoDiscreto,
    Expression<DateTime>? createdAt,
    Expression<DateTime>? updatedAt,
    Expression<DateTime>? deletedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (nome != null) 'nome': nome,
      if (email != null) 'email': email,
      if (nascimento != null) 'nascimento': nascimento,
      if (perfil != null) 'perfil': perfil,
      if (modoDiscreto != null) 'modo_discreto': modoDiscreto,
      if (createdAt != null) 'created_at': createdAt,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (deletedAt != null) 'deleted_at': deletedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  LocalUsersCompanion copyWith({
    Value<String>? id,
    Value<String>? nome,
    Value<String>? email,
    Value<DateTime>? nascimento,
    Value<String>? perfil,
    Value<bool>? modoDiscreto,
    Value<DateTime>? createdAt,
    Value<DateTime>? updatedAt,
    Value<DateTime?>? deletedAt,
    Value<int>? rowid,
  }) {
    return LocalUsersCompanion(
      id: id ?? this.id,
      nome: nome ?? this.nome,
      email: email ?? this.email,
      nascimento: nascimento ?? this.nascimento,
      perfil: perfil ?? this.perfil,
      modoDiscreto: modoDiscreto ?? this.modoDiscreto,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
      deletedAt: deletedAt ?? this.deletedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (nome.present) {
      map['nome'] = Variable<String>(nome.value);
    }
    if (email.present) {
      map['email'] = Variable<String>(email.value);
    }
    if (nascimento.present) {
      map['nascimento'] = Variable<DateTime>(nascimento.value);
    }
    if (perfil.present) {
      map['perfil'] = Variable<String>(perfil.value);
    }
    if (modoDiscreto.present) {
      map['modo_discreto'] = Variable<bool>(modoDiscreto.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    if (deletedAt.present) {
      map['deleted_at'] = Variable<DateTime>(deletedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('LocalUsersCompanion(')
          ..write('id: $id, ')
          ..write('nome: $nome, ')
          ..write('email: $email, ')
          ..write('nascimento: $nascimento, ')
          ..write('perfil: $perfil, ')
          ..write('modoDiscreto: $modoDiscreto, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('deletedAt: $deletedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $LocalConsentsTable extends LocalConsents
    with TableInfo<$LocalConsentsTable, LocalConsent> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $LocalConsentsTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _userIdMeta = const VerificationMeta('userId');
  @override
  late final GeneratedColumn<String> userId = GeneratedColumn<String>(
    'user_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _versaoMeta = const VerificationMeta('versao');
  @override
  late final GeneratedColumn<String> versao = GeneratedColumn<String>(
    'versao',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _escopoMeta = const VerificationMeta('escopo');
  @override
  late final GeneratedColumn<String> escopo = GeneratedColumn<String>(
    'escopo',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _aceitoEmMeta = const VerificationMeta(
    'aceitoEm',
  );
  @override
  late final GeneratedColumn<DateTime> aceitoEm = GeneratedColumn<DateTime>(
    'aceito_em',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _createdAtMeta = const VerificationMeta(
    'createdAt',
  );
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
    'created_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
    defaultValue: currentDateAndTime,
  );
  static const VerificationMeta _updatedAtMeta = const VerificationMeta(
    'updatedAt',
  );
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
    'updated_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
    defaultValue: currentDateAndTime,
  );
  static const VerificationMeta _deletedAtMeta = const VerificationMeta(
    'deletedAt',
  );
  @override
  late final GeneratedColumn<DateTime> deletedAt = GeneratedColumn<DateTime>(
    'deleted_at',
    aliasedName,
    true,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
  );
  @override
  List<GeneratedColumn> get $columns => [
    id,
    userId,
    versao,
    escopo,
    aceitoEm,
    createdAt,
    updatedAt,
    deletedAt,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'local_consents';
  @override
  VerificationContext validateIntegrity(
    Insertable<LocalConsent> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('user_id')) {
      context.handle(
        _userIdMeta,
        userId.isAcceptableOrUnknown(data['user_id']!, _userIdMeta),
      );
    } else if (isInserting) {
      context.missing(_userIdMeta);
    }
    if (data.containsKey('versao')) {
      context.handle(
        _versaoMeta,
        versao.isAcceptableOrUnknown(data['versao']!, _versaoMeta),
      );
    } else if (isInserting) {
      context.missing(_versaoMeta);
    }
    if (data.containsKey('escopo')) {
      context.handle(
        _escopoMeta,
        escopo.isAcceptableOrUnknown(data['escopo']!, _escopoMeta),
      );
    } else if (isInserting) {
      context.missing(_escopoMeta);
    }
    if (data.containsKey('aceito_em')) {
      context.handle(
        _aceitoEmMeta,
        aceitoEm.isAcceptableOrUnknown(data['aceito_em']!, _aceitoEmMeta),
      );
    } else if (isInserting) {
      context.missing(_aceitoEmMeta);
    }
    if (data.containsKey('created_at')) {
      context.handle(
        _createdAtMeta,
        createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta),
      );
    }
    if (data.containsKey('updated_at')) {
      context.handle(
        _updatedAtMeta,
        updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta),
      );
    }
    if (data.containsKey('deleted_at')) {
      context.handle(
        _deletedAtMeta,
        deletedAt.isAcceptableOrUnknown(data['deleted_at']!, _deletedAtMeta),
      );
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  LocalConsent map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return LocalConsent(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      userId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}user_id'],
      )!,
      versao: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}versao'],
      )!,
      escopo: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}escopo'],
      )!,
      aceitoEm: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}aceito_em'],
      )!,
      createdAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}created_at'],
      )!,
      updatedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}updated_at'],
      )!,
      deletedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}deleted_at'],
      ),
    );
  }

  @override
  $LocalConsentsTable createAlias(String alias) {
    return $LocalConsentsTable(attachedDatabase, alias);
  }
}

class LocalConsent extends DataClass implements Insertable<LocalConsent> {
  final String id;
  final String userId;
  final String versao;
  final String escopo;
  final DateTime aceitoEm;
  final DateTime createdAt;
  final DateTime updatedAt;
  final DateTime? deletedAt;
  const LocalConsent({
    required this.id,
    required this.userId,
    required this.versao,
    required this.escopo,
    required this.aceitoEm,
    required this.createdAt,
    required this.updatedAt,
    this.deletedAt,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['user_id'] = Variable<String>(userId);
    map['versao'] = Variable<String>(versao);
    map['escopo'] = Variable<String>(escopo);
    map['aceito_em'] = Variable<DateTime>(aceitoEm);
    map['created_at'] = Variable<DateTime>(createdAt);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    if (!nullToAbsent || deletedAt != null) {
      map['deleted_at'] = Variable<DateTime>(deletedAt);
    }
    return map;
  }

  LocalConsentsCompanion toCompanion(bool nullToAbsent) {
    return LocalConsentsCompanion(
      id: Value(id),
      userId: Value(userId),
      versao: Value(versao),
      escopo: Value(escopo),
      aceitoEm: Value(aceitoEm),
      createdAt: Value(createdAt),
      updatedAt: Value(updatedAt),
      deletedAt: deletedAt == null && nullToAbsent
          ? const Value.absent()
          : Value(deletedAt),
    );
  }

  factory LocalConsent.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return LocalConsent(
      id: serializer.fromJson<String>(json['id']),
      userId: serializer.fromJson<String>(json['userId']),
      versao: serializer.fromJson<String>(json['versao']),
      escopo: serializer.fromJson<String>(json['escopo']),
      aceitoEm: serializer.fromJson<DateTime>(json['aceitoEm']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
      deletedAt: serializer.fromJson<DateTime?>(json['deletedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'userId': serializer.toJson<String>(userId),
      'versao': serializer.toJson<String>(versao),
      'escopo': serializer.toJson<String>(escopo),
      'aceitoEm': serializer.toJson<DateTime>(aceitoEm),
      'createdAt': serializer.toJson<DateTime>(createdAt),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
      'deletedAt': serializer.toJson<DateTime?>(deletedAt),
    };
  }

  LocalConsent copyWith({
    String? id,
    String? userId,
    String? versao,
    String? escopo,
    DateTime? aceitoEm,
    DateTime? createdAt,
    DateTime? updatedAt,
    Value<DateTime?> deletedAt = const Value.absent(),
  }) => LocalConsent(
    id: id ?? this.id,
    userId: userId ?? this.userId,
    versao: versao ?? this.versao,
    escopo: escopo ?? this.escopo,
    aceitoEm: aceitoEm ?? this.aceitoEm,
    createdAt: createdAt ?? this.createdAt,
    updatedAt: updatedAt ?? this.updatedAt,
    deletedAt: deletedAt.present ? deletedAt.value : this.deletedAt,
  );
  LocalConsent copyWithCompanion(LocalConsentsCompanion data) {
    return LocalConsent(
      id: data.id.present ? data.id.value : this.id,
      userId: data.userId.present ? data.userId.value : this.userId,
      versao: data.versao.present ? data.versao.value : this.versao,
      escopo: data.escopo.present ? data.escopo.value : this.escopo,
      aceitoEm: data.aceitoEm.present ? data.aceitoEm.value : this.aceitoEm,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
      deletedAt: data.deletedAt.present ? data.deletedAt.value : this.deletedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('LocalConsent(')
          ..write('id: $id, ')
          ..write('userId: $userId, ')
          ..write('versao: $versao, ')
          ..write('escopo: $escopo, ')
          ..write('aceitoEm: $aceitoEm, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('deletedAt: $deletedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    id,
    userId,
    versao,
    escopo,
    aceitoEm,
    createdAt,
    updatedAt,
    deletedAt,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is LocalConsent &&
          other.id == this.id &&
          other.userId == this.userId &&
          other.versao == this.versao &&
          other.escopo == this.escopo &&
          other.aceitoEm == this.aceitoEm &&
          other.createdAt == this.createdAt &&
          other.updatedAt == this.updatedAt &&
          other.deletedAt == this.deletedAt);
}

class LocalConsentsCompanion extends UpdateCompanion<LocalConsent> {
  final Value<String> id;
  final Value<String> userId;
  final Value<String> versao;
  final Value<String> escopo;
  final Value<DateTime> aceitoEm;
  final Value<DateTime> createdAt;
  final Value<DateTime> updatedAt;
  final Value<DateTime?> deletedAt;
  final Value<int> rowid;
  const LocalConsentsCompanion({
    this.id = const Value.absent(),
    this.userId = const Value.absent(),
    this.versao = const Value.absent(),
    this.escopo = const Value.absent(),
    this.aceitoEm = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.deletedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  LocalConsentsCompanion.insert({
    required String id,
    required String userId,
    required String versao,
    required String escopo,
    required DateTime aceitoEm,
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.deletedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       userId = Value(userId),
       versao = Value(versao),
       escopo = Value(escopo),
       aceitoEm = Value(aceitoEm);
  static Insertable<LocalConsent> custom({
    Expression<String>? id,
    Expression<String>? userId,
    Expression<String>? versao,
    Expression<String>? escopo,
    Expression<DateTime>? aceitoEm,
    Expression<DateTime>? createdAt,
    Expression<DateTime>? updatedAt,
    Expression<DateTime>? deletedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (userId != null) 'user_id': userId,
      if (versao != null) 'versao': versao,
      if (escopo != null) 'escopo': escopo,
      if (aceitoEm != null) 'aceito_em': aceitoEm,
      if (createdAt != null) 'created_at': createdAt,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (deletedAt != null) 'deleted_at': deletedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  LocalConsentsCompanion copyWith({
    Value<String>? id,
    Value<String>? userId,
    Value<String>? versao,
    Value<String>? escopo,
    Value<DateTime>? aceitoEm,
    Value<DateTime>? createdAt,
    Value<DateTime>? updatedAt,
    Value<DateTime?>? deletedAt,
    Value<int>? rowid,
  }) {
    return LocalConsentsCompanion(
      id: id ?? this.id,
      userId: userId ?? this.userId,
      versao: versao ?? this.versao,
      escopo: escopo ?? this.escopo,
      aceitoEm: aceitoEm ?? this.aceitoEm,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
      deletedAt: deletedAt ?? this.deletedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (userId.present) {
      map['user_id'] = Variable<String>(userId.value);
    }
    if (versao.present) {
      map['versao'] = Variable<String>(versao.value);
    }
    if (escopo.present) {
      map['escopo'] = Variable<String>(escopo.value);
    }
    if (aceitoEm.present) {
      map['aceito_em'] = Variable<DateTime>(aceitoEm.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    if (deletedAt.present) {
      map['deleted_at'] = Variable<DateTime>(deletedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('LocalConsentsCompanion(')
          ..write('id: $id, ')
          ..write('userId: $userId, ')
          ..write('versao: $versao, ')
          ..write('escopo: $escopo, ')
          ..write('aceitoEm: $aceitoEm, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('deletedAt: $deletedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $LocalCoupleLinksTable extends LocalCoupleLinks
    with TableInfo<$LocalCoupleLinksTable, LocalCoupleLink> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $LocalCoupleLinksTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _ownerIdMeta = const VerificationMeta(
    'ownerId',
  );
  @override
  late final GeneratedColumn<String> ownerId = GeneratedColumn<String>(
    'owner_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _partnerIdMeta = const VerificationMeta(
    'partnerId',
  );
  @override
  late final GeneratedColumn<String> partnerId = GeneratedColumn<String>(
    'partner_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _statusMeta = const VerificationMeta('status');
  @override
  late final GeneratedColumn<String> status = GeneratedColumn<String>(
    'status',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
    defaultValue: const Constant('active'),
  );
  static const VerificationMeta _pausedAtMeta = const VerificationMeta(
    'pausedAt',
  );
  @override
  late final GeneratedColumn<DateTime> pausedAt = GeneratedColumn<DateTime>(
    'paused_at',
    aliasedName,
    true,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _createdAtMeta = const VerificationMeta(
    'createdAt',
  );
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
    'created_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
    defaultValue: currentDateAndTime,
  );
  static const VerificationMeta _updatedAtMeta = const VerificationMeta(
    'updatedAt',
  );
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
    'updated_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
    defaultValue: currentDateAndTime,
  );
  static const VerificationMeta _deletedAtMeta = const VerificationMeta(
    'deletedAt',
  );
  @override
  late final GeneratedColumn<DateTime> deletedAt = GeneratedColumn<DateTime>(
    'deleted_at',
    aliasedName,
    true,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
  );
  @override
  List<GeneratedColumn> get $columns => [
    id,
    ownerId,
    partnerId,
    status,
    pausedAt,
    createdAt,
    updatedAt,
    deletedAt,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'local_couple_links';
  @override
  VerificationContext validateIntegrity(
    Insertable<LocalCoupleLink> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('owner_id')) {
      context.handle(
        _ownerIdMeta,
        ownerId.isAcceptableOrUnknown(data['owner_id']!, _ownerIdMeta),
      );
    } else if (isInserting) {
      context.missing(_ownerIdMeta);
    }
    if (data.containsKey('partner_id')) {
      context.handle(
        _partnerIdMeta,
        partnerId.isAcceptableOrUnknown(data['partner_id']!, _partnerIdMeta),
      );
    } else if (isInserting) {
      context.missing(_partnerIdMeta);
    }
    if (data.containsKey('status')) {
      context.handle(
        _statusMeta,
        status.isAcceptableOrUnknown(data['status']!, _statusMeta),
      );
    }
    if (data.containsKey('paused_at')) {
      context.handle(
        _pausedAtMeta,
        pausedAt.isAcceptableOrUnknown(data['paused_at']!, _pausedAtMeta),
      );
    }
    if (data.containsKey('created_at')) {
      context.handle(
        _createdAtMeta,
        createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta),
      );
    }
    if (data.containsKey('updated_at')) {
      context.handle(
        _updatedAtMeta,
        updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta),
      );
    }
    if (data.containsKey('deleted_at')) {
      context.handle(
        _deletedAtMeta,
        deletedAt.isAcceptableOrUnknown(data['deleted_at']!, _deletedAtMeta),
      );
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  LocalCoupleLink map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return LocalCoupleLink(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      ownerId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}owner_id'],
      )!,
      partnerId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}partner_id'],
      )!,
      status: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}status'],
      )!,
      pausedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}paused_at'],
      ),
      createdAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}created_at'],
      )!,
      updatedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}updated_at'],
      )!,
      deletedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}deleted_at'],
      ),
    );
  }

  @override
  $LocalCoupleLinksTable createAlias(String alias) {
    return $LocalCoupleLinksTable(attachedDatabase, alias);
  }
}

class LocalCoupleLink extends DataClass implements Insertable<LocalCoupleLink> {
  final String id;
  final String ownerId;
  final String partnerId;
  final String status;
  final DateTime? pausedAt;
  final DateTime createdAt;
  final DateTime updatedAt;
  final DateTime? deletedAt;
  const LocalCoupleLink({
    required this.id,
    required this.ownerId,
    required this.partnerId,
    required this.status,
    this.pausedAt,
    required this.createdAt,
    required this.updatedAt,
    this.deletedAt,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['owner_id'] = Variable<String>(ownerId);
    map['partner_id'] = Variable<String>(partnerId);
    map['status'] = Variable<String>(status);
    if (!nullToAbsent || pausedAt != null) {
      map['paused_at'] = Variable<DateTime>(pausedAt);
    }
    map['created_at'] = Variable<DateTime>(createdAt);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    if (!nullToAbsent || deletedAt != null) {
      map['deleted_at'] = Variable<DateTime>(deletedAt);
    }
    return map;
  }

  LocalCoupleLinksCompanion toCompanion(bool nullToAbsent) {
    return LocalCoupleLinksCompanion(
      id: Value(id),
      ownerId: Value(ownerId),
      partnerId: Value(partnerId),
      status: Value(status),
      pausedAt: pausedAt == null && nullToAbsent
          ? const Value.absent()
          : Value(pausedAt),
      createdAt: Value(createdAt),
      updatedAt: Value(updatedAt),
      deletedAt: deletedAt == null && nullToAbsent
          ? const Value.absent()
          : Value(deletedAt),
    );
  }

  factory LocalCoupleLink.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return LocalCoupleLink(
      id: serializer.fromJson<String>(json['id']),
      ownerId: serializer.fromJson<String>(json['ownerId']),
      partnerId: serializer.fromJson<String>(json['partnerId']),
      status: serializer.fromJson<String>(json['status']),
      pausedAt: serializer.fromJson<DateTime?>(json['pausedAt']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
      deletedAt: serializer.fromJson<DateTime?>(json['deletedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'ownerId': serializer.toJson<String>(ownerId),
      'partnerId': serializer.toJson<String>(partnerId),
      'status': serializer.toJson<String>(status),
      'pausedAt': serializer.toJson<DateTime?>(pausedAt),
      'createdAt': serializer.toJson<DateTime>(createdAt),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
      'deletedAt': serializer.toJson<DateTime?>(deletedAt),
    };
  }

  LocalCoupleLink copyWith({
    String? id,
    String? ownerId,
    String? partnerId,
    String? status,
    Value<DateTime?> pausedAt = const Value.absent(),
    DateTime? createdAt,
    DateTime? updatedAt,
    Value<DateTime?> deletedAt = const Value.absent(),
  }) => LocalCoupleLink(
    id: id ?? this.id,
    ownerId: ownerId ?? this.ownerId,
    partnerId: partnerId ?? this.partnerId,
    status: status ?? this.status,
    pausedAt: pausedAt.present ? pausedAt.value : this.pausedAt,
    createdAt: createdAt ?? this.createdAt,
    updatedAt: updatedAt ?? this.updatedAt,
    deletedAt: deletedAt.present ? deletedAt.value : this.deletedAt,
  );
  LocalCoupleLink copyWithCompanion(LocalCoupleLinksCompanion data) {
    return LocalCoupleLink(
      id: data.id.present ? data.id.value : this.id,
      ownerId: data.ownerId.present ? data.ownerId.value : this.ownerId,
      partnerId: data.partnerId.present ? data.partnerId.value : this.partnerId,
      status: data.status.present ? data.status.value : this.status,
      pausedAt: data.pausedAt.present ? data.pausedAt.value : this.pausedAt,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
      deletedAt: data.deletedAt.present ? data.deletedAt.value : this.deletedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('LocalCoupleLink(')
          ..write('id: $id, ')
          ..write('ownerId: $ownerId, ')
          ..write('partnerId: $partnerId, ')
          ..write('status: $status, ')
          ..write('pausedAt: $pausedAt, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('deletedAt: $deletedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    id,
    ownerId,
    partnerId,
    status,
    pausedAt,
    createdAt,
    updatedAt,
    deletedAt,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is LocalCoupleLink &&
          other.id == this.id &&
          other.ownerId == this.ownerId &&
          other.partnerId == this.partnerId &&
          other.status == this.status &&
          other.pausedAt == this.pausedAt &&
          other.createdAt == this.createdAt &&
          other.updatedAt == this.updatedAt &&
          other.deletedAt == this.deletedAt);
}

class LocalCoupleLinksCompanion extends UpdateCompanion<LocalCoupleLink> {
  final Value<String> id;
  final Value<String> ownerId;
  final Value<String> partnerId;
  final Value<String> status;
  final Value<DateTime?> pausedAt;
  final Value<DateTime> createdAt;
  final Value<DateTime> updatedAt;
  final Value<DateTime?> deletedAt;
  final Value<int> rowid;
  const LocalCoupleLinksCompanion({
    this.id = const Value.absent(),
    this.ownerId = const Value.absent(),
    this.partnerId = const Value.absent(),
    this.status = const Value.absent(),
    this.pausedAt = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.deletedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  LocalCoupleLinksCompanion.insert({
    required String id,
    required String ownerId,
    required String partnerId,
    this.status = const Value.absent(),
    this.pausedAt = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.deletedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       ownerId = Value(ownerId),
       partnerId = Value(partnerId);
  static Insertable<LocalCoupleLink> custom({
    Expression<String>? id,
    Expression<String>? ownerId,
    Expression<String>? partnerId,
    Expression<String>? status,
    Expression<DateTime>? pausedAt,
    Expression<DateTime>? createdAt,
    Expression<DateTime>? updatedAt,
    Expression<DateTime>? deletedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (ownerId != null) 'owner_id': ownerId,
      if (partnerId != null) 'partner_id': partnerId,
      if (status != null) 'status': status,
      if (pausedAt != null) 'paused_at': pausedAt,
      if (createdAt != null) 'created_at': createdAt,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (deletedAt != null) 'deleted_at': deletedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  LocalCoupleLinksCompanion copyWith({
    Value<String>? id,
    Value<String>? ownerId,
    Value<String>? partnerId,
    Value<String>? status,
    Value<DateTime?>? pausedAt,
    Value<DateTime>? createdAt,
    Value<DateTime>? updatedAt,
    Value<DateTime?>? deletedAt,
    Value<int>? rowid,
  }) {
    return LocalCoupleLinksCompanion(
      id: id ?? this.id,
      ownerId: ownerId ?? this.ownerId,
      partnerId: partnerId ?? this.partnerId,
      status: status ?? this.status,
      pausedAt: pausedAt ?? this.pausedAt,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
      deletedAt: deletedAt ?? this.deletedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (ownerId.present) {
      map['owner_id'] = Variable<String>(ownerId.value);
    }
    if (partnerId.present) {
      map['partner_id'] = Variable<String>(partnerId.value);
    }
    if (status.present) {
      map['status'] = Variable<String>(status.value);
    }
    if (pausedAt.present) {
      map['paused_at'] = Variable<DateTime>(pausedAt.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    if (deletedAt.present) {
      map['deleted_at'] = Variable<DateTime>(deletedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('LocalCoupleLinksCompanion(')
          ..write('id: $id, ')
          ..write('ownerId: $ownerId, ')
          ..write('partnerId: $partnerId, ')
          ..write('status: $status, ')
          ..write('pausedAt: $pausedAt, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('deletedAt: $deletedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $LocalSharePermissionsTable extends LocalSharePermissions
    with TableInfo<$LocalSharePermissionsTable, LocalSharePermission> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $LocalSharePermissionsTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _linkIdMeta = const VerificationMeta('linkId');
  @override
  late final GeneratedColumn<String> linkId = GeneratedColumn<String>(
    'link_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _categoriaMeta = const VerificationMeta(
    'categoria',
  );
  @override
  late final GeneratedColumn<String> categoria = GeneratedColumn<String>(
    'categoria',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _liberadoMeta = const VerificationMeta(
    'liberado',
  );
  @override
  late final GeneratedColumn<bool> liberado = GeneratedColumn<bool>(
    'liberado',
    aliasedName,
    false,
    type: DriftSqlType.bool,
    requiredDuringInsert: false,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'CHECK ("liberado" IN (0, 1))',
    ),
    defaultValue: const Constant(false),
  );
  static const VerificationMeta _updatedAtMeta = const VerificationMeta(
    'updatedAt',
  );
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
    'updated_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
    defaultValue: currentDateAndTime,
  );
  static const VerificationMeta _deletedAtMeta = const VerificationMeta(
    'deletedAt',
  );
  @override
  late final GeneratedColumn<DateTime> deletedAt = GeneratedColumn<DateTime>(
    'deleted_at',
    aliasedName,
    true,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
  );
  @override
  List<GeneratedColumn> get $columns => [
    linkId,
    categoria,
    liberado,
    updatedAt,
    deletedAt,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'local_share_permissions';
  @override
  VerificationContext validateIntegrity(
    Insertable<LocalSharePermission> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('link_id')) {
      context.handle(
        _linkIdMeta,
        linkId.isAcceptableOrUnknown(data['link_id']!, _linkIdMeta),
      );
    } else if (isInserting) {
      context.missing(_linkIdMeta);
    }
    if (data.containsKey('categoria')) {
      context.handle(
        _categoriaMeta,
        categoria.isAcceptableOrUnknown(data['categoria']!, _categoriaMeta),
      );
    } else if (isInserting) {
      context.missing(_categoriaMeta);
    }
    if (data.containsKey('liberado')) {
      context.handle(
        _liberadoMeta,
        liberado.isAcceptableOrUnknown(data['liberado']!, _liberadoMeta),
      );
    }
    if (data.containsKey('updated_at')) {
      context.handle(
        _updatedAtMeta,
        updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta),
      );
    }
    if (data.containsKey('deleted_at')) {
      context.handle(
        _deletedAtMeta,
        deletedAt.isAcceptableOrUnknown(data['deleted_at']!, _deletedAtMeta),
      );
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {linkId, categoria};
  @override
  LocalSharePermission map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return LocalSharePermission(
      linkId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}link_id'],
      )!,
      categoria: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}categoria'],
      )!,
      liberado: attachedDatabase.typeMapping.read(
        DriftSqlType.bool,
        data['${effectivePrefix}liberado'],
      )!,
      updatedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}updated_at'],
      )!,
      deletedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}deleted_at'],
      ),
    );
  }

  @override
  $LocalSharePermissionsTable createAlias(String alias) {
    return $LocalSharePermissionsTable(attachedDatabase, alias);
  }
}

class LocalSharePermission extends DataClass
    implements Insertable<LocalSharePermission> {
  final String linkId;
  final String categoria;
  final bool liberado;
  final DateTime updatedAt;
  final DateTime? deletedAt;
  const LocalSharePermission({
    required this.linkId,
    required this.categoria,
    required this.liberado,
    required this.updatedAt,
    this.deletedAt,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['link_id'] = Variable<String>(linkId);
    map['categoria'] = Variable<String>(categoria);
    map['liberado'] = Variable<bool>(liberado);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    if (!nullToAbsent || deletedAt != null) {
      map['deleted_at'] = Variable<DateTime>(deletedAt);
    }
    return map;
  }

  LocalSharePermissionsCompanion toCompanion(bool nullToAbsent) {
    return LocalSharePermissionsCompanion(
      linkId: Value(linkId),
      categoria: Value(categoria),
      liberado: Value(liberado),
      updatedAt: Value(updatedAt),
      deletedAt: deletedAt == null && nullToAbsent
          ? const Value.absent()
          : Value(deletedAt),
    );
  }

  factory LocalSharePermission.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return LocalSharePermission(
      linkId: serializer.fromJson<String>(json['linkId']),
      categoria: serializer.fromJson<String>(json['categoria']),
      liberado: serializer.fromJson<bool>(json['liberado']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
      deletedAt: serializer.fromJson<DateTime?>(json['deletedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'linkId': serializer.toJson<String>(linkId),
      'categoria': serializer.toJson<String>(categoria),
      'liberado': serializer.toJson<bool>(liberado),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
      'deletedAt': serializer.toJson<DateTime?>(deletedAt),
    };
  }

  LocalSharePermission copyWith({
    String? linkId,
    String? categoria,
    bool? liberado,
    DateTime? updatedAt,
    Value<DateTime?> deletedAt = const Value.absent(),
  }) => LocalSharePermission(
    linkId: linkId ?? this.linkId,
    categoria: categoria ?? this.categoria,
    liberado: liberado ?? this.liberado,
    updatedAt: updatedAt ?? this.updatedAt,
    deletedAt: deletedAt.present ? deletedAt.value : this.deletedAt,
  );
  LocalSharePermission copyWithCompanion(LocalSharePermissionsCompanion data) {
    return LocalSharePermission(
      linkId: data.linkId.present ? data.linkId.value : this.linkId,
      categoria: data.categoria.present ? data.categoria.value : this.categoria,
      liberado: data.liberado.present ? data.liberado.value : this.liberado,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
      deletedAt: data.deletedAt.present ? data.deletedAt.value : this.deletedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('LocalSharePermission(')
          ..write('linkId: $linkId, ')
          ..write('categoria: $categoria, ')
          ..write('liberado: $liberado, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('deletedAt: $deletedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode =>
      Object.hash(linkId, categoria, liberado, updatedAt, deletedAt);
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is LocalSharePermission &&
          other.linkId == this.linkId &&
          other.categoria == this.categoria &&
          other.liberado == this.liberado &&
          other.updatedAt == this.updatedAt &&
          other.deletedAt == this.deletedAt);
}

class LocalSharePermissionsCompanion
    extends UpdateCompanion<LocalSharePermission> {
  final Value<String> linkId;
  final Value<String> categoria;
  final Value<bool> liberado;
  final Value<DateTime> updatedAt;
  final Value<DateTime?> deletedAt;
  final Value<int> rowid;
  const LocalSharePermissionsCompanion({
    this.linkId = const Value.absent(),
    this.categoria = const Value.absent(),
    this.liberado = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.deletedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  LocalSharePermissionsCompanion.insert({
    required String linkId,
    required String categoria,
    this.liberado = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.deletedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  }) : linkId = Value(linkId),
       categoria = Value(categoria);
  static Insertable<LocalSharePermission> custom({
    Expression<String>? linkId,
    Expression<String>? categoria,
    Expression<bool>? liberado,
    Expression<DateTime>? updatedAt,
    Expression<DateTime>? deletedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (linkId != null) 'link_id': linkId,
      if (categoria != null) 'categoria': categoria,
      if (liberado != null) 'liberado': liberado,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (deletedAt != null) 'deleted_at': deletedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  LocalSharePermissionsCompanion copyWith({
    Value<String>? linkId,
    Value<String>? categoria,
    Value<bool>? liberado,
    Value<DateTime>? updatedAt,
    Value<DateTime?>? deletedAt,
    Value<int>? rowid,
  }) {
    return LocalSharePermissionsCompanion(
      linkId: linkId ?? this.linkId,
      categoria: categoria ?? this.categoria,
      liberado: liberado ?? this.liberado,
      updatedAt: updatedAt ?? this.updatedAt,
      deletedAt: deletedAt ?? this.deletedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (linkId.present) {
      map['link_id'] = Variable<String>(linkId.value);
    }
    if (categoria.present) {
      map['categoria'] = Variable<String>(categoria.value);
    }
    if (liberado.present) {
      map['liberado'] = Variable<bool>(liberado.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    if (deletedAt.present) {
      map['deleted_at'] = Variable<DateTime>(deletedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('LocalSharePermissionsCompanion(')
          ..write('linkId: $linkId, ')
          ..write('categoria: $categoria, ')
          ..write('liberado: $liberado, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('deletedAt: $deletedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $LocalCyclesTable extends LocalCycles
    with TableInfo<$LocalCyclesTable, LocalCycle> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $LocalCyclesTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _ownerIdMeta = const VerificationMeta(
    'ownerId',
  );
  @override
  late final GeneratedColumn<String> ownerId = GeneratedColumn<String>(
    'owner_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _inicioMeta = const VerificationMeta('inicio');
  @override
  late final GeneratedColumn<DateTime> inicio = GeneratedColumn<DateTime>(
    'inicio',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _fimMeta = const VerificationMeta('fim');
  @override
  late final GeneratedColumn<DateTime> fim = GeneratedColumn<DateTime>(
    'fim',
    aliasedName,
    true,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _fluxoMedioMeta = const VerificationMeta(
    'fluxoMedio',
  );
  @override
  late final GeneratedColumn<String> fluxoMedio = GeneratedColumn<String>(
    'fluxo_medio',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _corMeta = const VerificationMeta('cor');
  @override
  late final GeneratedColumn<String> cor = GeneratedColumn<String>(
    'cor',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _coagulosMeta = const VerificationMeta(
    'coagulos',
  );
  @override
  late final GeneratedColumn<bool> coagulos = GeneratedColumn<bool>(
    'coagulos',
    aliasedName,
    true,
    type: DriftSqlType.bool,
    requiredDuringInsert: false,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'CHECK ("coagulos" IN (0, 1))',
    ),
  );
  static const VerificationMeta _createdAtMeta = const VerificationMeta(
    'createdAt',
  );
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
    'created_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
    defaultValue: currentDateAndTime,
  );
  static const VerificationMeta _updatedAtMeta = const VerificationMeta(
    'updatedAt',
  );
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
    'updated_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
    defaultValue: currentDateAndTime,
  );
  static const VerificationMeta _deletedAtMeta = const VerificationMeta(
    'deletedAt',
  );
  @override
  late final GeneratedColumn<DateTime> deletedAt = GeneratedColumn<DateTime>(
    'deleted_at',
    aliasedName,
    true,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
  );
  @override
  List<GeneratedColumn> get $columns => [
    id,
    ownerId,
    inicio,
    fim,
    fluxoMedio,
    cor,
    coagulos,
    createdAt,
    updatedAt,
    deletedAt,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'local_cycles';
  @override
  VerificationContext validateIntegrity(
    Insertable<LocalCycle> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('owner_id')) {
      context.handle(
        _ownerIdMeta,
        ownerId.isAcceptableOrUnknown(data['owner_id']!, _ownerIdMeta),
      );
    } else if (isInserting) {
      context.missing(_ownerIdMeta);
    }
    if (data.containsKey('inicio')) {
      context.handle(
        _inicioMeta,
        inicio.isAcceptableOrUnknown(data['inicio']!, _inicioMeta),
      );
    } else if (isInserting) {
      context.missing(_inicioMeta);
    }
    if (data.containsKey('fim')) {
      context.handle(
        _fimMeta,
        fim.isAcceptableOrUnknown(data['fim']!, _fimMeta),
      );
    }
    if (data.containsKey('fluxo_medio')) {
      context.handle(
        _fluxoMedioMeta,
        fluxoMedio.isAcceptableOrUnknown(data['fluxo_medio']!, _fluxoMedioMeta),
      );
    }
    if (data.containsKey('cor')) {
      context.handle(
        _corMeta,
        cor.isAcceptableOrUnknown(data['cor']!, _corMeta),
      );
    }
    if (data.containsKey('coagulos')) {
      context.handle(
        _coagulosMeta,
        coagulos.isAcceptableOrUnknown(data['coagulos']!, _coagulosMeta),
      );
    }
    if (data.containsKey('created_at')) {
      context.handle(
        _createdAtMeta,
        createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta),
      );
    }
    if (data.containsKey('updated_at')) {
      context.handle(
        _updatedAtMeta,
        updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta),
      );
    }
    if (data.containsKey('deleted_at')) {
      context.handle(
        _deletedAtMeta,
        deletedAt.isAcceptableOrUnknown(data['deleted_at']!, _deletedAtMeta),
      );
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  LocalCycle map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return LocalCycle(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      ownerId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}owner_id'],
      )!,
      inicio: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}inicio'],
      )!,
      fim: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}fim'],
      ),
      fluxoMedio: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}fluxo_medio'],
      ),
      cor: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}cor'],
      ),
      coagulos: attachedDatabase.typeMapping.read(
        DriftSqlType.bool,
        data['${effectivePrefix}coagulos'],
      ),
      createdAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}created_at'],
      )!,
      updatedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}updated_at'],
      )!,
      deletedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}deleted_at'],
      ),
    );
  }

  @override
  $LocalCyclesTable createAlias(String alias) {
    return $LocalCyclesTable(attachedDatabase, alias);
  }
}

class LocalCycle extends DataClass implements Insertable<LocalCycle> {
  final String id;
  final String ownerId;
  final DateTime inicio;
  final DateTime? fim;
  final String? fluxoMedio;
  final String? cor;
  final bool? coagulos;
  final DateTime createdAt;
  final DateTime updatedAt;
  final DateTime? deletedAt;
  const LocalCycle({
    required this.id,
    required this.ownerId,
    required this.inicio,
    this.fim,
    this.fluxoMedio,
    this.cor,
    this.coagulos,
    required this.createdAt,
    required this.updatedAt,
    this.deletedAt,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['owner_id'] = Variable<String>(ownerId);
    map['inicio'] = Variable<DateTime>(inicio);
    if (!nullToAbsent || fim != null) {
      map['fim'] = Variable<DateTime>(fim);
    }
    if (!nullToAbsent || fluxoMedio != null) {
      map['fluxo_medio'] = Variable<String>(fluxoMedio);
    }
    if (!nullToAbsent || cor != null) {
      map['cor'] = Variable<String>(cor);
    }
    if (!nullToAbsent || coagulos != null) {
      map['coagulos'] = Variable<bool>(coagulos);
    }
    map['created_at'] = Variable<DateTime>(createdAt);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    if (!nullToAbsent || deletedAt != null) {
      map['deleted_at'] = Variable<DateTime>(deletedAt);
    }
    return map;
  }

  LocalCyclesCompanion toCompanion(bool nullToAbsent) {
    return LocalCyclesCompanion(
      id: Value(id),
      ownerId: Value(ownerId),
      inicio: Value(inicio),
      fim: fim == null && nullToAbsent ? const Value.absent() : Value(fim),
      fluxoMedio: fluxoMedio == null && nullToAbsent
          ? const Value.absent()
          : Value(fluxoMedio),
      cor: cor == null && nullToAbsent ? const Value.absent() : Value(cor),
      coagulos: coagulos == null && nullToAbsent
          ? const Value.absent()
          : Value(coagulos),
      createdAt: Value(createdAt),
      updatedAt: Value(updatedAt),
      deletedAt: deletedAt == null && nullToAbsent
          ? const Value.absent()
          : Value(deletedAt),
    );
  }

  factory LocalCycle.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return LocalCycle(
      id: serializer.fromJson<String>(json['id']),
      ownerId: serializer.fromJson<String>(json['ownerId']),
      inicio: serializer.fromJson<DateTime>(json['inicio']),
      fim: serializer.fromJson<DateTime?>(json['fim']),
      fluxoMedio: serializer.fromJson<String?>(json['fluxoMedio']),
      cor: serializer.fromJson<String?>(json['cor']),
      coagulos: serializer.fromJson<bool?>(json['coagulos']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
      deletedAt: serializer.fromJson<DateTime?>(json['deletedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'ownerId': serializer.toJson<String>(ownerId),
      'inicio': serializer.toJson<DateTime>(inicio),
      'fim': serializer.toJson<DateTime?>(fim),
      'fluxoMedio': serializer.toJson<String?>(fluxoMedio),
      'cor': serializer.toJson<String?>(cor),
      'coagulos': serializer.toJson<bool?>(coagulos),
      'createdAt': serializer.toJson<DateTime>(createdAt),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
      'deletedAt': serializer.toJson<DateTime?>(deletedAt),
    };
  }

  LocalCycle copyWith({
    String? id,
    String? ownerId,
    DateTime? inicio,
    Value<DateTime?> fim = const Value.absent(),
    Value<String?> fluxoMedio = const Value.absent(),
    Value<String?> cor = const Value.absent(),
    Value<bool?> coagulos = const Value.absent(),
    DateTime? createdAt,
    DateTime? updatedAt,
    Value<DateTime?> deletedAt = const Value.absent(),
  }) => LocalCycle(
    id: id ?? this.id,
    ownerId: ownerId ?? this.ownerId,
    inicio: inicio ?? this.inicio,
    fim: fim.present ? fim.value : this.fim,
    fluxoMedio: fluxoMedio.present ? fluxoMedio.value : this.fluxoMedio,
    cor: cor.present ? cor.value : this.cor,
    coagulos: coagulos.present ? coagulos.value : this.coagulos,
    createdAt: createdAt ?? this.createdAt,
    updatedAt: updatedAt ?? this.updatedAt,
    deletedAt: deletedAt.present ? deletedAt.value : this.deletedAt,
  );
  LocalCycle copyWithCompanion(LocalCyclesCompanion data) {
    return LocalCycle(
      id: data.id.present ? data.id.value : this.id,
      ownerId: data.ownerId.present ? data.ownerId.value : this.ownerId,
      inicio: data.inicio.present ? data.inicio.value : this.inicio,
      fim: data.fim.present ? data.fim.value : this.fim,
      fluxoMedio: data.fluxoMedio.present
          ? data.fluxoMedio.value
          : this.fluxoMedio,
      cor: data.cor.present ? data.cor.value : this.cor,
      coagulos: data.coagulos.present ? data.coagulos.value : this.coagulos,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
      deletedAt: data.deletedAt.present ? data.deletedAt.value : this.deletedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('LocalCycle(')
          ..write('id: $id, ')
          ..write('ownerId: $ownerId, ')
          ..write('inicio: $inicio, ')
          ..write('fim: $fim, ')
          ..write('fluxoMedio: $fluxoMedio, ')
          ..write('cor: $cor, ')
          ..write('coagulos: $coagulos, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('deletedAt: $deletedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    id,
    ownerId,
    inicio,
    fim,
    fluxoMedio,
    cor,
    coagulos,
    createdAt,
    updatedAt,
    deletedAt,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is LocalCycle &&
          other.id == this.id &&
          other.ownerId == this.ownerId &&
          other.inicio == this.inicio &&
          other.fim == this.fim &&
          other.fluxoMedio == this.fluxoMedio &&
          other.cor == this.cor &&
          other.coagulos == this.coagulos &&
          other.createdAt == this.createdAt &&
          other.updatedAt == this.updatedAt &&
          other.deletedAt == this.deletedAt);
}

class LocalCyclesCompanion extends UpdateCompanion<LocalCycle> {
  final Value<String> id;
  final Value<String> ownerId;
  final Value<DateTime> inicio;
  final Value<DateTime?> fim;
  final Value<String?> fluxoMedio;
  final Value<String?> cor;
  final Value<bool?> coagulos;
  final Value<DateTime> createdAt;
  final Value<DateTime> updatedAt;
  final Value<DateTime?> deletedAt;
  final Value<int> rowid;
  const LocalCyclesCompanion({
    this.id = const Value.absent(),
    this.ownerId = const Value.absent(),
    this.inicio = const Value.absent(),
    this.fim = const Value.absent(),
    this.fluxoMedio = const Value.absent(),
    this.cor = const Value.absent(),
    this.coagulos = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.deletedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  LocalCyclesCompanion.insert({
    required String id,
    required String ownerId,
    required DateTime inicio,
    this.fim = const Value.absent(),
    this.fluxoMedio = const Value.absent(),
    this.cor = const Value.absent(),
    this.coagulos = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.deletedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       ownerId = Value(ownerId),
       inicio = Value(inicio);
  static Insertable<LocalCycle> custom({
    Expression<String>? id,
    Expression<String>? ownerId,
    Expression<DateTime>? inicio,
    Expression<DateTime>? fim,
    Expression<String>? fluxoMedio,
    Expression<String>? cor,
    Expression<bool>? coagulos,
    Expression<DateTime>? createdAt,
    Expression<DateTime>? updatedAt,
    Expression<DateTime>? deletedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (ownerId != null) 'owner_id': ownerId,
      if (inicio != null) 'inicio': inicio,
      if (fim != null) 'fim': fim,
      if (fluxoMedio != null) 'fluxo_medio': fluxoMedio,
      if (cor != null) 'cor': cor,
      if (coagulos != null) 'coagulos': coagulos,
      if (createdAt != null) 'created_at': createdAt,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (deletedAt != null) 'deleted_at': deletedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  LocalCyclesCompanion copyWith({
    Value<String>? id,
    Value<String>? ownerId,
    Value<DateTime>? inicio,
    Value<DateTime?>? fim,
    Value<String?>? fluxoMedio,
    Value<String?>? cor,
    Value<bool?>? coagulos,
    Value<DateTime>? createdAt,
    Value<DateTime>? updatedAt,
    Value<DateTime?>? deletedAt,
    Value<int>? rowid,
  }) {
    return LocalCyclesCompanion(
      id: id ?? this.id,
      ownerId: ownerId ?? this.ownerId,
      inicio: inicio ?? this.inicio,
      fim: fim ?? this.fim,
      fluxoMedio: fluxoMedio ?? this.fluxoMedio,
      cor: cor ?? this.cor,
      coagulos: coagulos ?? this.coagulos,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
      deletedAt: deletedAt ?? this.deletedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (ownerId.present) {
      map['owner_id'] = Variable<String>(ownerId.value);
    }
    if (inicio.present) {
      map['inicio'] = Variable<DateTime>(inicio.value);
    }
    if (fim.present) {
      map['fim'] = Variable<DateTime>(fim.value);
    }
    if (fluxoMedio.present) {
      map['fluxo_medio'] = Variable<String>(fluxoMedio.value);
    }
    if (cor.present) {
      map['cor'] = Variable<String>(cor.value);
    }
    if (coagulos.present) {
      map['coagulos'] = Variable<bool>(coagulos.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    if (deletedAt.present) {
      map['deleted_at'] = Variable<DateTime>(deletedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('LocalCyclesCompanion(')
          ..write('id: $id, ')
          ..write('ownerId: $ownerId, ')
          ..write('inicio: $inicio, ')
          ..write('fim: $fim, ')
          ..write('fluxoMedio: $fluxoMedio, ')
          ..write('cor: $cor, ')
          ..write('coagulos: $coagulos, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('deletedAt: $deletedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $LocalContraceptivesTable extends LocalContraceptives
    with TableInfo<$LocalContraceptivesTable, LocalContraceptive> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $LocalContraceptivesTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _ownerIdMeta = const VerificationMeta(
    'ownerId',
  );
  @override
  late final GeneratedColumn<String> ownerId = GeneratedColumn<String>(
    'owner_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _tipoMeta = const VerificationMeta('tipo');
  @override
  late final GeneratedColumn<String> tipo = GeneratedColumn<String>(
    'tipo',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _suprimeOvulacaoMeta = const VerificationMeta(
    'suprimeOvulacao',
  );
  @override
  late final GeneratedColumn<bool> suprimeOvulacao = GeneratedColumn<bool>(
    'suprime_ovulacao',
    aliasedName,
    false,
    type: DriftSqlType.bool,
    requiredDuringInsert: false,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'CHECK ("suprime_ovulacao" IN (0, 1))',
    ),
    defaultValue: const Constant(false),
  );
  static const VerificationMeta _inicioMeta = const VerificationMeta('inicio');
  @override
  late final GeneratedColumn<DateTime> inicio = GeneratedColumn<DateTime>(
    'inicio',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _fimMeta = const VerificationMeta('fim');
  @override
  late final GeneratedColumn<DateTime> fim = GeneratedColumn<DateTime>(
    'fim',
    aliasedName,
    true,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _createdAtMeta = const VerificationMeta(
    'createdAt',
  );
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
    'created_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
    defaultValue: currentDateAndTime,
  );
  static const VerificationMeta _updatedAtMeta = const VerificationMeta(
    'updatedAt',
  );
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
    'updated_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
    defaultValue: currentDateAndTime,
  );
  static const VerificationMeta _deletedAtMeta = const VerificationMeta(
    'deletedAt',
  );
  @override
  late final GeneratedColumn<DateTime> deletedAt = GeneratedColumn<DateTime>(
    'deleted_at',
    aliasedName,
    true,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
  );
  @override
  List<GeneratedColumn> get $columns => [
    id,
    ownerId,
    tipo,
    suprimeOvulacao,
    inicio,
    fim,
    createdAt,
    updatedAt,
    deletedAt,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'local_contraceptives';
  @override
  VerificationContext validateIntegrity(
    Insertable<LocalContraceptive> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('owner_id')) {
      context.handle(
        _ownerIdMeta,
        ownerId.isAcceptableOrUnknown(data['owner_id']!, _ownerIdMeta),
      );
    } else if (isInserting) {
      context.missing(_ownerIdMeta);
    }
    if (data.containsKey('tipo')) {
      context.handle(
        _tipoMeta,
        tipo.isAcceptableOrUnknown(data['tipo']!, _tipoMeta),
      );
    } else if (isInserting) {
      context.missing(_tipoMeta);
    }
    if (data.containsKey('suprime_ovulacao')) {
      context.handle(
        _suprimeOvulacaoMeta,
        suprimeOvulacao.isAcceptableOrUnknown(
          data['suprime_ovulacao']!,
          _suprimeOvulacaoMeta,
        ),
      );
    }
    if (data.containsKey('inicio')) {
      context.handle(
        _inicioMeta,
        inicio.isAcceptableOrUnknown(data['inicio']!, _inicioMeta),
      );
    } else if (isInserting) {
      context.missing(_inicioMeta);
    }
    if (data.containsKey('fim')) {
      context.handle(
        _fimMeta,
        fim.isAcceptableOrUnknown(data['fim']!, _fimMeta),
      );
    }
    if (data.containsKey('created_at')) {
      context.handle(
        _createdAtMeta,
        createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta),
      );
    }
    if (data.containsKey('updated_at')) {
      context.handle(
        _updatedAtMeta,
        updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta),
      );
    }
    if (data.containsKey('deleted_at')) {
      context.handle(
        _deletedAtMeta,
        deletedAt.isAcceptableOrUnknown(data['deleted_at']!, _deletedAtMeta),
      );
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  LocalContraceptive map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return LocalContraceptive(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      ownerId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}owner_id'],
      )!,
      tipo: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}tipo'],
      )!,
      suprimeOvulacao: attachedDatabase.typeMapping.read(
        DriftSqlType.bool,
        data['${effectivePrefix}suprime_ovulacao'],
      )!,
      inicio: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}inicio'],
      )!,
      fim: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}fim'],
      ),
      createdAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}created_at'],
      )!,
      updatedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}updated_at'],
      )!,
      deletedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}deleted_at'],
      ),
    );
  }

  @override
  $LocalContraceptivesTable createAlias(String alias) {
    return $LocalContraceptivesTable(attachedDatabase, alias);
  }
}

class LocalContraceptive extends DataClass
    implements Insertable<LocalContraceptive> {
  final String id;
  final String ownerId;
  final String tipo;
  final bool suprimeOvulacao;
  final DateTime inicio;
  final DateTime? fim;
  final DateTime createdAt;
  final DateTime updatedAt;
  final DateTime? deletedAt;
  const LocalContraceptive({
    required this.id,
    required this.ownerId,
    required this.tipo,
    required this.suprimeOvulacao,
    required this.inicio,
    this.fim,
    required this.createdAt,
    required this.updatedAt,
    this.deletedAt,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['owner_id'] = Variable<String>(ownerId);
    map['tipo'] = Variable<String>(tipo);
    map['suprime_ovulacao'] = Variable<bool>(suprimeOvulacao);
    map['inicio'] = Variable<DateTime>(inicio);
    if (!nullToAbsent || fim != null) {
      map['fim'] = Variable<DateTime>(fim);
    }
    map['created_at'] = Variable<DateTime>(createdAt);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    if (!nullToAbsent || deletedAt != null) {
      map['deleted_at'] = Variable<DateTime>(deletedAt);
    }
    return map;
  }

  LocalContraceptivesCompanion toCompanion(bool nullToAbsent) {
    return LocalContraceptivesCompanion(
      id: Value(id),
      ownerId: Value(ownerId),
      tipo: Value(tipo),
      suprimeOvulacao: Value(suprimeOvulacao),
      inicio: Value(inicio),
      fim: fim == null && nullToAbsent ? const Value.absent() : Value(fim),
      createdAt: Value(createdAt),
      updatedAt: Value(updatedAt),
      deletedAt: deletedAt == null && nullToAbsent
          ? const Value.absent()
          : Value(deletedAt),
    );
  }

  factory LocalContraceptive.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return LocalContraceptive(
      id: serializer.fromJson<String>(json['id']),
      ownerId: serializer.fromJson<String>(json['ownerId']),
      tipo: serializer.fromJson<String>(json['tipo']),
      suprimeOvulacao: serializer.fromJson<bool>(json['suprimeOvulacao']),
      inicio: serializer.fromJson<DateTime>(json['inicio']),
      fim: serializer.fromJson<DateTime?>(json['fim']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
      deletedAt: serializer.fromJson<DateTime?>(json['deletedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'ownerId': serializer.toJson<String>(ownerId),
      'tipo': serializer.toJson<String>(tipo),
      'suprimeOvulacao': serializer.toJson<bool>(suprimeOvulacao),
      'inicio': serializer.toJson<DateTime>(inicio),
      'fim': serializer.toJson<DateTime?>(fim),
      'createdAt': serializer.toJson<DateTime>(createdAt),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
      'deletedAt': serializer.toJson<DateTime?>(deletedAt),
    };
  }

  LocalContraceptive copyWith({
    String? id,
    String? ownerId,
    String? tipo,
    bool? suprimeOvulacao,
    DateTime? inicio,
    Value<DateTime?> fim = const Value.absent(),
    DateTime? createdAt,
    DateTime? updatedAt,
    Value<DateTime?> deletedAt = const Value.absent(),
  }) => LocalContraceptive(
    id: id ?? this.id,
    ownerId: ownerId ?? this.ownerId,
    tipo: tipo ?? this.tipo,
    suprimeOvulacao: suprimeOvulacao ?? this.suprimeOvulacao,
    inicio: inicio ?? this.inicio,
    fim: fim.present ? fim.value : this.fim,
    createdAt: createdAt ?? this.createdAt,
    updatedAt: updatedAt ?? this.updatedAt,
    deletedAt: deletedAt.present ? deletedAt.value : this.deletedAt,
  );
  LocalContraceptive copyWithCompanion(LocalContraceptivesCompanion data) {
    return LocalContraceptive(
      id: data.id.present ? data.id.value : this.id,
      ownerId: data.ownerId.present ? data.ownerId.value : this.ownerId,
      tipo: data.tipo.present ? data.tipo.value : this.tipo,
      suprimeOvulacao: data.suprimeOvulacao.present
          ? data.suprimeOvulacao.value
          : this.suprimeOvulacao,
      inicio: data.inicio.present ? data.inicio.value : this.inicio,
      fim: data.fim.present ? data.fim.value : this.fim,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
      deletedAt: data.deletedAt.present ? data.deletedAt.value : this.deletedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('LocalContraceptive(')
          ..write('id: $id, ')
          ..write('ownerId: $ownerId, ')
          ..write('tipo: $tipo, ')
          ..write('suprimeOvulacao: $suprimeOvulacao, ')
          ..write('inicio: $inicio, ')
          ..write('fim: $fim, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('deletedAt: $deletedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    id,
    ownerId,
    tipo,
    suprimeOvulacao,
    inicio,
    fim,
    createdAt,
    updatedAt,
    deletedAt,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is LocalContraceptive &&
          other.id == this.id &&
          other.ownerId == this.ownerId &&
          other.tipo == this.tipo &&
          other.suprimeOvulacao == this.suprimeOvulacao &&
          other.inicio == this.inicio &&
          other.fim == this.fim &&
          other.createdAt == this.createdAt &&
          other.updatedAt == this.updatedAt &&
          other.deletedAt == this.deletedAt);
}

class LocalContraceptivesCompanion extends UpdateCompanion<LocalContraceptive> {
  final Value<String> id;
  final Value<String> ownerId;
  final Value<String> tipo;
  final Value<bool> suprimeOvulacao;
  final Value<DateTime> inicio;
  final Value<DateTime?> fim;
  final Value<DateTime> createdAt;
  final Value<DateTime> updatedAt;
  final Value<DateTime?> deletedAt;
  final Value<int> rowid;
  const LocalContraceptivesCompanion({
    this.id = const Value.absent(),
    this.ownerId = const Value.absent(),
    this.tipo = const Value.absent(),
    this.suprimeOvulacao = const Value.absent(),
    this.inicio = const Value.absent(),
    this.fim = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.deletedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  LocalContraceptivesCompanion.insert({
    required String id,
    required String ownerId,
    required String tipo,
    this.suprimeOvulacao = const Value.absent(),
    required DateTime inicio,
    this.fim = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.deletedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       ownerId = Value(ownerId),
       tipo = Value(tipo),
       inicio = Value(inicio);
  static Insertable<LocalContraceptive> custom({
    Expression<String>? id,
    Expression<String>? ownerId,
    Expression<String>? tipo,
    Expression<bool>? suprimeOvulacao,
    Expression<DateTime>? inicio,
    Expression<DateTime>? fim,
    Expression<DateTime>? createdAt,
    Expression<DateTime>? updatedAt,
    Expression<DateTime>? deletedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (ownerId != null) 'owner_id': ownerId,
      if (tipo != null) 'tipo': tipo,
      if (suprimeOvulacao != null) 'suprime_ovulacao': suprimeOvulacao,
      if (inicio != null) 'inicio': inicio,
      if (fim != null) 'fim': fim,
      if (createdAt != null) 'created_at': createdAt,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (deletedAt != null) 'deleted_at': deletedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  LocalContraceptivesCompanion copyWith({
    Value<String>? id,
    Value<String>? ownerId,
    Value<String>? tipo,
    Value<bool>? suprimeOvulacao,
    Value<DateTime>? inicio,
    Value<DateTime?>? fim,
    Value<DateTime>? createdAt,
    Value<DateTime>? updatedAt,
    Value<DateTime?>? deletedAt,
    Value<int>? rowid,
  }) {
    return LocalContraceptivesCompanion(
      id: id ?? this.id,
      ownerId: ownerId ?? this.ownerId,
      tipo: tipo ?? this.tipo,
      suprimeOvulacao: suprimeOvulacao ?? this.suprimeOvulacao,
      inicio: inicio ?? this.inicio,
      fim: fim ?? this.fim,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
      deletedAt: deletedAt ?? this.deletedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (ownerId.present) {
      map['owner_id'] = Variable<String>(ownerId.value);
    }
    if (tipo.present) {
      map['tipo'] = Variable<String>(tipo.value);
    }
    if (suprimeOvulacao.present) {
      map['suprime_ovulacao'] = Variable<bool>(suprimeOvulacao.value);
    }
    if (inicio.present) {
      map['inicio'] = Variable<DateTime>(inicio.value);
    }
    if (fim.present) {
      map['fim'] = Variable<DateTime>(fim.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    if (deletedAt.present) {
      map['deleted_at'] = Variable<DateTime>(deletedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('LocalContraceptivesCompanion(')
          ..write('id: $id, ')
          ..write('ownerId: $ownerId, ')
          ..write('tipo: $tipo, ')
          ..write('suprimeOvulacao: $suprimeOvulacao, ')
          ..write('inicio: $inicio, ')
          ..write('fim: $fim, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('deletedAt: $deletedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $LocalDailyLogsTable extends LocalDailyLogs
    with TableInfo<$LocalDailyLogsTable, LocalDailyLog> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $LocalDailyLogsTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _ownerIdMeta = const VerificationMeta(
    'ownerId',
  );
  @override
  late final GeneratedColumn<String> ownerId = GeneratedColumn<String>(
    'owner_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _dataMeta = const VerificationMeta('data');
  @override
  late final GeneratedColumn<DateTime> data = GeneratedColumn<DateTime>(
    'data',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _humorJsonMeta = const VerificationMeta(
    'humorJson',
  );
  @override
  late final GeneratedColumn<String> humorJson = GeneratedColumn<String>(
    'humor_json',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
    defaultValue: const Constant('[]'),
  );
  static const VerificationMeta _humorIntensidadeMeta = const VerificationMeta(
    'humorIntensidade',
  );
  @override
  late final GeneratedColumn<int> humorIntensidade = GeneratedColumn<int>(
    'humor_intensidade',
    aliasedName,
    true,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _doresJsonMeta = const VerificationMeta(
    'doresJson',
  );
  @override
  late final GeneratedColumn<String> doresJson = GeneratedColumn<String>(
    'dores_json',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
    defaultValue: const Constant('{}'),
  );
  static const VerificationMeta _sensacoesJsonMeta = const VerificationMeta(
    'sensacoesJson',
  );
  @override
  late final GeneratedColumn<String> sensacoesJson = GeneratedColumn<String>(
    'sensacoes_json',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
    defaultValue: const Constant('[]'),
  );
  static const VerificationMeta _desejoMeta = const VerificationMeta('desejo');
  @override
  late final GeneratedColumn<String> desejo = GeneratedColumn<String>(
    'desejo',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _vontadesJsonMeta = const VerificationMeta(
    'vontadesJson',
  );
  @override
  late final GeneratedColumn<String> vontadesJson = GeneratedColumn<String>(
    'vontades_json',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
    defaultValue: const Constant('[]'),
  );
  static const VerificationMeta _tempBasalMeta = const VerificationMeta(
    'tempBasal',
  );
  @override
  late final GeneratedColumn<double> tempBasal = GeneratedColumn<double>(
    'temp_basal',
    aliasedName,
    true,
    type: DriftSqlType.double,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _testeLhMeta = const VerificationMeta(
    'testeLh',
  );
  @override
  late final GeneratedColumn<String> testeLh = GeneratedColumn<String>(
    'teste_lh',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _pesoKgMeta = const VerificationMeta('pesoKg');
  @override
  late final GeneratedColumn<double> pesoKg = GeneratedColumn<double>(
    'peso_kg',
    aliasedName,
    true,
    type: DriftSqlType.double,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _medicamentosJsonMeta = const VerificationMeta(
    'medicamentosJson',
  );
  @override
  late final GeneratedColumn<String> medicamentosJson = GeneratedColumn<String>(
    'medicamentos_json',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
    defaultValue: const Constant('[]'),
  );
  static const VerificationMeta _createdAtMeta = const VerificationMeta(
    'createdAt',
  );
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
    'created_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
    defaultValue: currentDateAndTime,
  );
  static const VerificationMeta _updatedAtMeta = const VerificationMeta(
    'updatedAt',
  );
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
    'updated_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
    defaultValue: currentDateAndTime,
  );
  static const VerificationMeta _deletedAtMeta = const VerificationMeta(
    'deletedAt',
  );
  @override
  late final GeneratedColumn<DateTime> deletedAt = GeneratedColumn<DateTime>(
    'deleted_at',
    aliasedName,
    true,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
  );
  @override
  List<GeneratedColumn> get $columns => [
    id,
    ownerId,
    data,
    humorJson,
    humorIntensidade,
    doresJson,
    sensacoesJson,
    desejo,
    vontadesJson,
    tempBasal,
    testeLh,
    pesoKg,
    medicamentosJson,
    createdAt,
    updatedAt,
    deletedAt,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'local_daily_logs';
  @override
  VerificationContext validateIntegrity(
    Insertable<LocalDailyLog> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('owner_id')) {
      context.handle(
        _ownerIdMeta,
        ownerId.isAcceptableOrUnknown(data['owner_id']!, _ownerIdMeta),
      );
    } else if (isInserting) {
      context.missing(_ownerIdMeta);
    }
    if (data.containsKey('data')) {
      context.handle(
        _dataMeta,
        this.data.isAcceptableOrUnknown(data['data']!, _dataMeta),
      );
    } else if (isInserting) {
      context.missing(_dataMeta);
    }
    if (data.containsKey('humor_json')) {
      context.handle(
        _humorJsonMeta,
        humorJson.isAcceptableOrUnknown(data['humor_json']!, _humorJsonMeta),
      );
    }
    if (data.containsKey('humor_intensidade')) {
      context.handle(
        _humorIntensidadeMeta,
        humorIntensidade.isAcceptableOrUnknown(
          data['humor_intensidade']!,
          _humorIntensidadeMeta,
        ),
      );
    }
    if (data.containsKey('dores_json')) {
      context.handle(
        _doresJsonMeta,
        doresJson.isAcceptableOrUnknown(data['dores_json']!, _doresJsonMeta),
      );
    }
    if (data.containsKey('sensacoes_json')) {
      context.handle(
        _sensacoesJsonMeta,
        sensacoesJson.isAcceptableOrUnknown(
          data['sensacoes_json']!,
          _sensacoesJsonMeta,
        ),
      );
    }
    if (data.containsKey('desejo')) {
      context.handle(
        _desejoMeta,
        desejo.isAcceptableOrUnknown(data['desejo']!, _desejoMeta),
      );
    }
    if (data.containsKey('vontades_json')) {
      context.handle(
        _vontadesJsonMeta,
        vontadesJson.isAcceptableOrUnknown(
          data['vontades_json']!,
          _vontadesJsonMeta,
        ),
      );
    }
    if (data.containsKey('temp_basal')) {
      context.handle(
        _tempBasalMeta,
        tempBasal.isAcceptableOrUnknown(data['temp_basal']!, _tempBasalMeta),
      );
    }
    if (data.containsKey('teste_lh')) {
      context.handle(
        _testeLhMeta,
        testeLh.isAcceptableOrUnknown(data['teste_lh']!, _testeLhMeta),
      );
    }
    if (data.containsKey('peso_kg')) {
      context.handle(
        _pesoKgMeta,
        pesoKg.isAcceptableOrUnknown(data['peso_kg']!, _pesoKgMeta),
      );
    }
    if (data.containsKey('medicamentos_json')) {
      context.handle(
        _medicamentosJsonMeta,
        medicamentosJson.isAcceptableOrUnknown(
          data['medicamentos_json']!,
          _medicamentosJsonMeta,
        ),
      );
    }
    if (data.containsKey('created_at')) {
      context.handle(
        _createdAtMeta,
        createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta),
      );
    }
    if (data.containsKey('updated_at')) {
      context.handle(
        _updatedAtMeta,
        updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta),
      );
    }
    if (data.containsKey('deleted_at')) {
      context.handle(
        _deletedAtMeta,
        deletedAt.isAcceptableOrUnknown(data['deleted_at']!, _deletedAtMeta),
      );
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  LocalDailyLog map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return LocalDailyLog(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      ownerId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}owner_id'],
      )!,
      data: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}data'],
      )!,
      humorJson: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}humor_json'],
      )!,
      humorIntensidade: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}humor_intensidade'],
      ),
      doresJson: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}dores_json'],
      )!,
      sensacoesJson: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}sensacoes_json'],
      )!,
      desejo: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}desejo'],
      ),
      vontadesJson: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}vontades_json'],
      )!,
      tempBasal: attachedDatabase.typeMapping.read(
        DriftSqlType.double,
        data['${effectivePrefix}temp_basal'],
      ),
      testeLh: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}teste_lh'],
      ),
      pesoKg: attachedDatabase.typeMapping.read(
        DriftSqlType.double,
        data['${effectivePrefix}peso_kg'],
      ),
      medicamentosJson: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}medicamentos_json'],
      )!,
      createdAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}created_at'],
      )!,
      updatedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}updated_at'],
      )!,
      deletedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}deleted_at'],
      ),
    );
  }

  @override
  $LocalDailyLogsTable createAlias(String alias) {
    return $LocalDailyLogsTable(attachedDatabase, alias);
  }
}

class LocalDailyLog extends DataClass implements Insertable<LocalDailyLog> {
  final String id;
  final String ownerId;
  final DateTime data;
  final String humorJson;
  final int? humorIntensidade;
  final String doresJson;
  final String sensacoesJson;
  final String? desejo;
  final String vontadesJson;
  final double? tempBasal;
  final String? testeLh;
  final double? pesoKg;
  final String medicamentosJson;
  final DateTime createdAt;
  final DateTime updatedAt;
  final DateTime? deletedAt;
  const LocalDailyLog({
    required this.id,
    required this.ownerId,
    required this.data,
    required this.humorJson,
    this.humorIntensidade,
    required this.doresJson,
    required this.sensacoesJson,
    this.desejo,
    required this.vontadesJson,
    this.tempBasal,
    this.testeLh,
    this.pesoKg,
    required this.medicamentosJson,
    required this.createdAt,
    required this.updatedAt,
    this.deletedAt,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['owner_id'] = Variable<String>(ownerId);
    map['data'] = Variable<DateTime>(data);
    map['humor_json'] = Variable<String>(humorJson);
    if (!nullToAbsent || humorIntensidade != null) {
      map['humor_intensidade'] = Variable<int>(humorIntensidade);
    }
    map['dores_json'] = Variable<String>(doresJson);
    map['sensacoes_json'] = Variable<String>(sensacoesJson);
    if (!nullToAbsent || desejo != null) {
      map['desejo'] = Variable<String>(desejo);
    }
    map['vontades_json'] = Variable<String>(vontadesJson);
    if (!nullToAbsent || tempBasal != null) {
      map['temp_basal'] = Variable<double>(tempBasal);
    }
    if (!nullToAbsent || testeLh != null) {
      map['teste_lh'] = Variable<String>(testeLh);
    }
    if (!nullToAbsent || pesoKg != null) {
      map['peso_kg'] = Variable<double>(pesoKg);
    }
    map['medicamentos_json'] = Variable<String>(medicamentosJson);
    map['created_at'] = Variable<DateTime>(createdAt);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    if (!nullToAbsent || deletedAt != null) {
      map['deleted_at'] = Variable<DateTime>(deletedAt);
    }
    return map;
  }

  LocalDailyLogsCompanion toCompanion(bool nullToAbsent) {
    return LocalDailyLogsCompanion(
      id: Value(id),
      ownerId: Value(ownerId),
      data: Value(data),
      humorJson: Value(humorJson),
      humorIntensidade: humorIntensidade == null && nullToAbsent
          ? const Value.absent()
          : Value(humorIntensidade),
      doresJson: Value(doresJson),
      sensacoesJson: Value(sensacoesJson),
      desejo: desejo == null && nullToAbsent
          ? const Value.absent()
          : Value(desejo),
      vontadesJson: Value(vontadesJson),
      tempBasal: tempBasal == null && nullToAbsent
          ? const Value.absent()
          : Value(tempBasal),
      testeLh: testeLh == null && nullToAbsent
          ? const Value.absent()
          : Value(testeLh),
      pesoKg: pesoKg == null && nullToAbsent
          ? const Value.absent()
          : Value(pesoKg),
      medicamentosJson: Value(medicamentosJson),
      createdAt: Value(createdAt),
      updatedAt: Value(updatedAt),
      deletedAt: deletedAt == null && nullToAbsent
          ? const Value.absent()
          : Value(deletedAt),
    );
  }

  factory LocalDailyLog.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return LocalDailyLog(
      id: serializer.fromJson<String>(json['id']),
      ownerId: serializer.fromJson<String>(json['ownerId']),
      data: serializer.fromJson<DateTime>(json['data']),
      humorJson: serializer.fromJson<String>(json['humorJson']),
      humorIntensidade: serializer.fromJson<int?>(json['humorIntensidade']),
      doresJson: serializer.fromJson<String>(json['doresJson']),
      sensacoesJson: serializer.fromJson<String>(json['sensacoesJson']),
      desejo: serializer.fromJson<String?>(json['desejo']),
      vontadesJson: serializer.fromJson<String>(json['vontadesJson']),
      tempBasal: serializer.fromJson<double?>(json['tempBasal']),
      testeLh: serializer.fromJson<String?>(json['testeLh']),
      pesoKg: serializer.fromJson<double?>(json['pesoKg']),
      medicamentosJson: serializer.fromJson<String>(json['medicamentosJson']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
      deletedAt: serializer.fromJson<DateTime?>(json['deletedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'ownerId': serializer.toJson<String>(ownerId),
      'data': serializer.toJson<DateTime>(data),
      'humorJson': serializer.toJson<String>(humorJson),
      'humorIntensidade': serializer.toJson<int?>(humorIntensidade),
      'doresJson': serializer.toJson<String>(doresJson),
      'sensacoesJson': serializer.toJson<String>(sensacoesJson),
      'desejo': serializer.toJson<String?>(desejo),
      'vontadesJson': serializer.toJson<String>(vontadesJson),
      'tempBasal': serializer.toJson<double?>(tempBasal),
      'testeLh': serializer.toJson<String?>(testeLh),
      'pesoKg': serializer.toJson<double?>(pesoKg),
      'medicamentosJson': serializer.toJson<String>(medicamentosJson),
      'createdAt': serializer.toJson<DateTime>(createdAt),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
      'deletedAt': serializer.toJson<DateTime?>(deletedAt),
    };
  }

  LocalDailyLog copyWith({
    String? id,
    String? ownerId,
    DateTime? data,
    String? humorJson,
    Value<int?> humorIntensidade = const Value.absent(),
    String? doresJson,
    String? sensacoesJson,
    Value<String?> desejo = const Value.absent(),
    String? vontadesJson,
    Value<double?> tempBasal = const Value.absent(),
    Value<String?> testeLh = const Value.absent(),
    Value<double?> pesoKg = const Value.absent(),
    String? medicamentosJson,
    DateTime? createdAt,
    DateTime? updatedAt,
    Value<DateTime?> deletedAt = const Value.absent(),
  }) => LocalDailyLog(
    id: id ?? this.id,
    ownerId: ownerId ?? this.ownerId,
    data: data ?? this.data,
    humorJson: humorJson ?? this.humorJson,
    humorIntensidade: humorIntensidade.present
        ? humorIntensidade.value
        : this.humorIntensidade,
    doresJson: doresJson ?? this.doresJson,
    sensacoesJson: sensacoesJson ?? this.sensacoesJson,
    desejo: desejo.present ? desejo.value : this.desejo,
    vontadesJson: vontadesJson ?? this.vontadesJson,
    tempBasal: tempBasal.present ? tempBasal.value : this.tempBasal,
    testeLh: testeLh.present ? testeLh.value : this.testeLh,
    pesoKg: pesoKg.present ? pesoKg.value : this.pesoKg,
    medicamentosJson: medicamentosJson ?? this.medicamentosJson,
    createdAt: createdAt ?? this.createdAt,
    updatedAt: updatedAt ?? this.updatedAt,
    deletedAt: deletedAt.present ? deletedAt.value : this.deletedAt,
  );
  LocalDailyLog copyWithCompanion(LocalDailyLogsCompanion data) {
    return LocalDailyLog(
      id: data.id.present ? data.id.value : this.id,
      ownerId: data.ownerId.present ? data.ownerId.value : this.ownerId,
      data: data.data.present ? data.data.value : this.data,
      humorJson: data.humorJson.present ? data.humorJson.value : this.humorJson,
      humorIntensidade: data.humorIntensidade.present
          ? data.humorIntensidade.value
          : this.humorIntensidade,
      doresJson: data.doresJson.present ? data.doresJson.value : this.doresJson,
      sensacoesJson: data.sensacoesJson.present
          ? data.sensacoesJson.value
          : this.sensacoesJson,
      desejo: data.desejo.present ? data.desejo.value : this.desejo,
      vontadesJson: data.vontadesJson.present
          ? data.vontadesJson.value
          : this.vontadesJson,
      tempBasal: data.tempBasal.present ? data.tempBasal.value : this.tempBasal,
      testeLh: data.testeLh.present ? data.testeLh.value : this.testeLh,
      pesoKg: data.pesoKg.present ? data.pesoKg.value : this.pesoKg,
      medicamentosJson: data.medicamentosJson.present
          ? data.medicamentosJson.value
          : this.medicamentosJson,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
      deletedAt: data.deletedAt.present ? data.deletedAt.value : this.deletedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('LocalDailyLog(')
          ..write('id: $id, ')
          ..write('ownerId: $ownerId, ')
          ..write('data: $data, ')
          ..write('humorJson: $humorJson, ')
          ..write('humorIntensidade: $humorIntensidade, ')
          ..write('doresJson: $doresJson, ')
          ..write('sensacoesJson: $sensacoesJson, ')
          ..write('desejo: $desejo, ')
          ..write('vontadesJson: $vontadesJson, ')
          ..write('tempBasal: $tempBasal, ')
          ..write('testeLh: $testeLh, ')
          ..write('pesoKg: $pesoKg, ')
          ..write('medicamentosJson: $medicamentosJson, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('deletedAt: $deletedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    id,
    ownerId,
    data,
    humorJson,
    humorIntensidade,
    doresJson,
    sensacoesJson,
    desejo,
    vontadesJson,
    tempBasal,
    testeLh,
    pesoKg,
    medicamentosJson,
    createdAt,
    updatedAt,
    deletedAt,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is LocalDailyLog &&
          other.id == this.id &&
          other.ownerId == this.ownerId &&
          other.data == this.data &&
          other.humorJson == this.humorJson &&
          other.humorIntensidade == this.humorIntensidade &&
          other.doresJson == this.doresJson &&
          other.sensacoesJson == this.sensacoesJson &&
          other.desejo == this.desejo &&
          other.vontadesJson == this.vontadesJson &&
          other.tempBasal == this.tempBasal &&
          other.testeLh == this.testeLh &&
          other.pesoKg == this.pesoKg &&
          other.medicamentosJson == this.medicamentosJson &&
          other.createdAt == this.createdAt &&
          other.updatedAt == this.updatedAt &&
          other.deletedAt == this.deletedAt);
}

class LocalDailyLogsCompanion extends UpdateCompanion<LocalDailyLog> {
  final Value<String> id;
  final Value<String> ownerId;
  final Value<DateTime> data;
  final Value<String> humorJson;
  final Value<int?> humorIntensidade;
  final Value<String> doresJson;
  final Value<String> sensacoesJson;
  final Value<String?> desejo;
  final Value<String> vontadesJson;
  final Value<double?> tempBasal;
  final Value<String?> testeLh;
  final Value<double?> pesoKg;
  final Value<String> medicamentosJson;
  final Value<DateTime> createdAt;
  final Value<DateTime> updatedAt;
  final Value<DateTime?> deletedAt;
  final Value<int> rowid;
  const LocalDailyLogsCompanion({
    this.id = const Value.absent(),
    this.ownerId = const Value.absent(),
    this.data = const Value.absent(),
    this.humorJson = const Value.absent(),
    this.humorIntensidade = const Value.absent(),
    this.doresJson = const Value.absent(),
    this.sensacoesJson = const Value.absent(),
    this.desejo = const Value.absent(),
    this.vontadesJson = const Value.absent(),
    this.tempBasal = const Value.absent(),
    this.testeLh = const Value.absent(),
    this.pesoKg = const Value.absent(),
    this.medicamentosJson = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.deletedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  LocalDailyLogsCompanion.insert({
    required String id,
    required String ownerId,
    required DateTime data,
    this.humorJson = const Value.absent(),
    this.humorIntensidade = const Value.absent(),
    this.doresJson = const Value.absent(),
    this.sensacoesJson = const Value.absent(),
    this.desejo = const Value.absent(),
    this.vontadesJson = const Value.absent(),
    this.tempBasal = const Value.absent(),
    this.testeLh = const Value.absent(),
    this.pesoKg = const Value.absent(),
    this.medicamentosJson = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.deletedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       ownerId = Value(ownerId),
       data = Value(data);
  static Insertable<LocalDailyLog> custom({
    Expression<String>? id,
    Expression<String>? ownerId,
    Expression<DateTime>? data,
    Expression<String>? humorJson,
    Expression<int>? humorIntensidade,
    Expression<String>? doresJson,
    Expression<String>? sensacoesJson,
    Expression<String>? desejo,
    Expression<String>? vontadesJson,
    Expression<double>? tempBasal,
    Expression<String>? testeLh,
    Expression<double>? pesoKg,
    Expression<String>? medicamentosJson,
    Expression<DateTime>? createdAt,
    Expression<DateTime>? updatedAt,
    Expression<DateTime>? deletedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (ownerId != null) 'owner_id': ownerId,
      if (data != null) 'data': data,
      if (humorJson != null) 'humor_json': humorJson,
      if (humorIntensidade != null) 'humor_intensidade': humorIntensidade,
      if (doresJson != null) 'dores_json': doresJson,
      if (sensacoesJson != null) 'sensacoes_json': sensacoesJson,
      if (desejo != null) 'desejo': desejo,
      if (vontadesJson != null) 'vontades_json': vontadesJson,
      if (tempBasal != null) 'temp_basal': tempBasal,
      if (testeLh != null) 'teste_lh': testeLh,
      if (pesoKg != null) 'peso_kg': pesoKg,
      if (medicamentosJson != null) 'medicamentos_json': medicamentosJson,
      if (createdAt != null) 'created_at': createdAt,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (deletedAt != null) 'deleted_at': deletedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  LocalDailyLogsCompanion copyWith({
    Value<String>? id,
    Value<String>? ownerId,
    Value<DateTime>? data,
    Value<String>? humorJson,
    Value<int?>? humorIntensidade,
    Value<String>? doresJson,
    Value<String>? sensacoesJson,
    Value<String?>? desejo,
    Value<String>? vontadesJson,
    Value<double?>? tempBasal,
    Value<String?>? testeLh,
    Value<double?>? pesoKg,
    Value<String>? medicamentosJson,
    Value<DateTime>? createdAt,
    Value<DateTime>? updatedAt,
    Value<DateTime?>? deletedAt,
    Value<int>? rowid,
  }) {
    return LocalDailyLogsCompanion(
      id: id ?? this.id,
      ownerId: ownerId ?? this.ownerId,
      data: data ?? this.data,
      humorJson: humorJson ?? this.humorJson,
      humorIntensidade: humorIntensidade ?? this.humorIntensidade,
      doresJson: doresJson ?? this.doresJson,
      sensacoesJson: sensacoesJson ?? this.sensacoesJson,
      desejo: desejo ?? this.desejo,
      vontadesJson: vontadesJson ?? this.vontadesJson,
      tempBasal: tempBasal ?? this.tempBasal,
      testeLh: testeLh ?? this.testeLh,
      pesoKg: pesoKg ?? this.pesoKg,
      medicamentosJson: medicamentosJson ?? this.medicamentosJson,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
      deletedAt: deletedAt ?? this.deletedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (ownerId.present) {
      map['owner_id'] = Variable<String>(ownerId.value);
    }
    if (data.present) {
      map['data'] = Variable<DateTime>(data.value);
    }
    if (humorJson.present) {
      map['humor_json'] = Variable<String>(humorJson.value);
    }
    if (humorIntensidade.present) {
      map['humor_intensidade'] = Variable<int>(humorIntensidade.value);
    }
    if (doresJson.present) {
      map['dores_json'] = Variable<String>(doresJson.value);
    }
    if (sensacoesJson.present) {
      map['sensacoes_json'] = Variable<String>(sensacoesJson.value);
    }
    if (desejo.present) {
      map['desejo'] = Variable<String>(desejo.value);
    }
    if (vontadesJson.present) {
      map['vontades_json'] = Variable<String>(vontadesJson.value);
    }
    if (tempBasal.present) {
      map['temp_basal'] = Variable<double>(tempBasal.value);
    }
    if (testeLh.present) {
      map['teste_lh'] = Variable<String>(testeLh.value);
    }
    if (pesoKg.present) {
      map['peso_kg'] = Variable<double>(pesoKg.value);
    }
    if (medicamentosJson.present) {
      map['medicamentos_json'] = Variable<String>(medicamentosJson.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    if (deletedAt.present) {
      map['deleted_at'] = Variable<DateTime>(deletedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('LocalDailyLogsCompanion(')
          ..write('id: $id, ')
          ..write('ownerId: $ownerId, ')
          ..write('data: $data, ')
          ..write('humorJson: $humorJson, ')
          ..write('humorIntensidade: $humorIntensidade, ')
          ..write('doresJson: $doresJson, ')
          ..write('sensacoesJson: $sensacoesJson, ')
          ..write('desejo: $desejo, ')
          ..write('vontadesJson: $vontadesJson, ')
          ..write('tempBasal: $tempBasal, ')
          ..write('testeLh: $testeLh, ')
          ..write('pesoKg: $pesoKg, ')
          ..write('medicamentosJson: $medicamentosJson, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('deletedAt: $deletedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $LocalPrivateNotesTable extends LocalPrivateNotes
    with TableInfo<$LocalPrivateNotesTable, LocalPrivateNote> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $LocalPrivateNotesTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _ownerIdMeta = const VerificationMeta(
    'ownerId',
  );
  @override
  late final GeneratedColumn<String> ownerId = GeneratedColumn<String>(
    'owner_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _dataMeta = const VerificationMeta('data');
  @override
  late final GeneratedColumn<DateTime> data = GeneratedColumn<DateTime>(
    'data',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _textoMeta = const VerificationMeta('texto');
  @override
  late final GeneratedColumn<String> texto = GeneratedColumn<String>(
    'texto',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _compartilhadaMeta = const VerificationMeta(
    'compartilhada',
  );
  @override
  late final GeneratedColumn<bool> compartilhada = GeneratedColumn<bool>(
    'compartilhada',
    aliasedName,
    false,
    type: DriftSqlType.bool,
    requiredDuringInsert: false,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'CHECK ("compartilhada" IN (0, 1))',
    ),
    defaultValue: const Constant(false),
  );
  static const VerificationMeta _createdAtMeta = const VerificationMeta(
    'createdAt',
  );
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
    'created_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
    defaultValue: currentDateAndTime,
  );
  static const VerificationMeta _updatedAtMeta = const VerificationMeta(
    'updatedAt',
  );
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
    'updated_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
    defaultValue: currentDateAndTime,
  );
  static const VerificationMeta _deletedAtMeta = const VerificationMeta(
    'deletedAt',
  );
  @override
  late final GeneratedColumn<DateTime> deletedAt = GeneratedColumn<DateTime>(
    'deleted_at',
    aliasedName,
    true,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
  );
  @override
  List<GeneratedColumn> get $columns => [
    id,
    ownerId,
    data,
    texto,
    compartilhada,
    createdAt,
    updatedAt,
    deletedAt,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'local_private_notes';
  @override
  VerificationContext validateIntegrity(
    Insertable<LocalPrivateNote> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('owner_id')) {
      context.handle(
        _ownerIdMeta,
        ownerId.isAcceptableOrUnknown(data['owner_id']!, _ownerIdMeta),
      );
    } else if (isInserting) {
      context.missing(_ownerIdMeta);
    }
    if (data.containsKey('data')) {
      context.handle(
        _dataMeta,
        this.data.isAcceptableOrUnknown(data['data']!, _dataMeta),
      );
    } else if (isInserting) {
      context.missing(_dataMeta);
    }
    if (data.containsKey('texto')) {
      context.handle(
        _textoMeta,
        texto.isAcceptableOrUnknown(data['texto']!, _textoMeta),
      );
    } else if (isInserting) {
      context.missing(_textoMeta);
    }
    if (data.containsKey('compartilhada')) {
      context.handle(
        _compartilhadaMeta,
        compartilhada.isAcceptableOrUnknown(
          data['compartilhada']!,
          _compartilhadaMeta,
        ),
      );
    }
    if (data.containsKey('created_at')) {
      context.handle(
        _createdAtMeta,
        createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta),
      );
    }
    if (data.containsKey('updated_at')) {
      context.handle(
        _updatedAtMeta,
        updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta),
      );
    }
    if (data.containsKey('deleted_at')) {
      context.handle(
        _deletedAtMeta,
        deletedAt.isAcceptableOrUnknown(data['deleted_at']!, _deletedAtMeta),
      );
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  LocalPrivateNote map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return LocalPrivateNote(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      ownerId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}owner_id'],
      )!,
      data: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}data'],
      )!,
      texto: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}texto'],
      )!,
      compartilhada: attachedDatabase.typeMapping.read(
        DriftSqlType.bool,
        data['${effectivePrefix}compartilhada'],
      )!,
      createdAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}created_at'],
      )!,
      updatedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}updated_at'],
      )!,
      deletedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}deleted_at'],
      ),
    );
  }

  @override
  $LocalPrivateNotesTable createAlias(String alias) {
    return $LocalPrivateNotesTable(attachedDatabase, alias);
  }
}

class LocalPrivateNote extends DataClass
    implements Insertable<LocalPrivateNote> {
  final String id;
  final String ownerId;
  final DateTime data;
  final String texto;
  final bool compartilhada;
  final DateTime createdAt;
  final DateTime updatedAt;
  final DateTime? deletedAt;
  const LocalPrivateNote({
    required this.id,
    required this.ownerId,
    required this.data,
    required this.texto,
    required this.compartilhada,
    required this.createdAt,
    required this.updatedAt,
    this.deletedAt,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['owner_id'] = Variable<String>(ownerId);
    map['data'] = Variable<DateTime>(data);
    map['texto'] = Variable<String>(texto);
    map['compartilhada'] = Variable<bool>(compartilhada);
    map['created_at'] = Variable<DateTime>(createdAt);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    if (!nullToAbsent || deletedAt != null) {
      map['deleted_at'] = Variable<DateTime>(deletedAt);
    }
    return map;
  }

  LocalPrivateNotesCompanion toCompanion(bool nullToAbsent) {
    return LocalPrivateNotesCompanion(
      id: Value(id),
      ownerId: Value(ownerId),
      data: Value(data),
      texto: Value(texto),
      compartilhada: Value(compartilhada),
      createdAt: Value(createdAt),
      updatedAt: Value(updatedAt),
      deletedAt: deletedAt == null && nullToAbsent
          ? const Value.absent()
          : Value(deletedAt),
    );
  }

  factory LocalPrivateNote.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return LocalPrivateNote(
      id: serializer.fromJson<String>(json['id']),
      ownerId: serializer.fromJson<String>(json['ownerId']),
      data: serializer.fromJson<DateTime>(json['data']),
      texto: serializer.fromJson<String>(json['texto']),
      compartilhada: serializer.fromJson<bool>(json['compartilhada']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
      deletedAt: serializer.fromJson<DateTime?>(json['deletedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'ownerId': serializer.toJson<String>(ownerId),
      'data': serializer.toJson<DateTime>(data),
      'texto': serializer.toJson<String>(texto),
      'compartilhada': serializer.toJson<bool>(compartilhada),
      'createdAt': serializer.toJson<DateTime>(createdAt),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
      'deletedAt': serializer.toJson<DateTime?>(deletedAt),
    };
  }

  LocalPrivateNote copyWith({
    String? id,
    String? ownerId,
    DateTime? data,
    String? texto,
    bool? compartilhada,
    DateTime? createdAt,
    DateTime? updatedAt,
    Value<DateTime?> deletedAt = const Value.absent(),
  }) => LocalPrivateNote(
    id: id ?? this.id,
    ownerId: ownerId ?? this.ownerId,
    data: data ?? this.data,
    texto: texto ?? this.texto,
    compartilhada: compartilhada ?? this.compartilhada,
    createdAt: createdAt ?? this.createdAt,
    updatedAt: updatedAt ?? this.updatedAt,
    deletedAt: deletedAt.present ? deletedAt.value : this.deletedAt,
  );
  LocalPrivateNote copyWithCompanion(LocalPrivateNotesCompanion data) {
    return LocalPrivateNote(
      id: data.id.present ? data.id.value : this.id,
      ownerId: data.ownerId.present ? data.ownerId.value : this.ownerId,
      data: data.data.present ? data.data.value : this.data,
      texto: data.texto.present ? data.texto.value : this.texto,
      compartilhada: data.compartilhada.present
          ? data.compartilhada.value
          : this.compartilhada,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
      deletedAt: data.deletedAt.present ? data.deletedAt.value : this.deletedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('LocalPrivateNote(')
          ..write('id: $id, ')
          ..write('ownerId: $ownerId, ')
          ..write('data: $data, ')
          ..write('texto: $texto, ')
          ..write('compartilhada: $compartilhada, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('deletedAt: $deletedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    id,
    ownerId,
    data,
    texto,
    compartilhada,
    createdAt,
    updatedAt,
    deletedAt,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is LocalPrivateNote &&
          other.id == this.id &&
          other.ownerId == this.ownerId &&
          other.data == this.data &&
          other.texto == this.texto &&
          other.compartilhada == this.compartilhada &&
          other.createdAt == this.createdAt &&
          other.updatedAt == this.updatedAt &&
          other.deletedAt == this.deletedAt);
}

class LocalPrivateNotesCompanion extends UpdateCompanion<LocalPrivateNote> {
  final Value<String> id;
  final Value<String> ownerId;
  final Value<DateTime> data;
  final Value<String> texto;
  final Value<bool> compartilhada;
  final Value<DateTime> createdAt;
  final Value<DateTime> updatedAt;
  final Value<DateTime?> deletedAt;
  final Value<int> rowid;
  const LocalPrivateNotesCompanion({
    this.id = const Value.absent(),
    this.ownerId = const Value.absent(),
    this.data = const Value.absent(),
    this.texto = const Value.absent(),
    this.compartilhada = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.deletedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  LocalPrivateNotesCompanion.insert({
    required String id,
    required String ownerId,
    required DateTime data,
    required String texto,
    this.compartilhada = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.deletedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       ownerId = Value(ownerId),
       data = Value(data),
       texto = Value(texto);
  static Insertable<LocalPrivateNote> custom({
    Expression<String>? id,
    Expression<String>? ownerId,
    Expression<DateTime>? data,
    Expression<String>? texto,
    Expression<bool>? compartilhada,
    Expression<DateTime>? createdAt,
    Expression<DateTime>? updatedAt,
    Expression<DateTime>? deletedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (ownerId != null) 'owner_id': ownerId,
      if (data != null) 'data': data,
      if (texto != null) 'texto': texto,
      if (compartilhada != null) 'compartilhada': compartilhada,
      if (createdAt != null) 'created_at': createdAt,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (deletedAt != null) 'deleted_at': deletedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  LocalPrivateNotesCompanion copyWith({
    Value<String>? id,
    Value<String>? ownerId,
    Value<DateTime>? data,
    Value<String>? texto,
    Value<bool>? compartilhada,
    Value<DateTime>? createdAt,
    Value<DateTime>? updatedAt,
    Value<DateTime?>? deletedAt,
    Value<int>? rowid,
  }) {
    return LocalPrivateNotesCompanion(
      id: id ?? this.id,
      ownerId: ownerId ?? this.ownerId,
      data: data ?? this.data,
      texto: texto ?? this.texto,
      compartilhada: compartilhada ?? this.compartilhada,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
      deletedAt: deletedAt ?? this.deletedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (ownerId.present) {
      map['owner_id'] = Variable<String>(ownerId.value);
    }
    if (data.present) {
      map['data'] = Variable<DateTime>(data.value);
    }
    if (texto.present) {
      map['texto'] = Variable<String>(texto.value);
    }
    if (compartilhada.present) {
      map['compartilhada'] = Variable<bool>(compartilhada.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    if (deletedAt.present) {
      map['deleted_at'] = Variable<DateTime>(deletedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('LocalPrivateNotesCompanion(')
          ..write('id: $id, ')
          ..write('ownerId: $ownerId, ')
          ..write('data: $data, ')
          ..write('texto: $texto, ')
          ..write('compartilhada: $compartilhada, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('deletedAt: $deletedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $LocalSyncOutboxTable extends LocalSyncOutbox
    with TableInfo<$LocalSyncOutboxTable, LocalSyncOutboxData> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $LocalSyncOutboxTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _mutationIdMeta = const VerificationMeta(
    'mutationId',
  );
  @override
  late final GeneratedColumn<String> mutationId = GeneratedColumn<String>(
    'mutation_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _entityMeta = const VerificationMeta('entity');
  @override
  late final GeneratedColumn<String> entity = GeneratedColumn<String>(
    'entity',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _entityIdMeta = const VerificationMeta(
    'entityId',
  );
  @override
  late final GeneratedColumn<String> entityId = GeneratedColumn<String>(
    'entity_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _operationMeta = const VerificationMeta(
    'operation',
  );
  @override
  late final GeneratedColumn<String> operation = GeneratedColumn<String>(
    'operation',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _payloadJsonMeta = const VerificationMeta(
    'payloadJson',
  );
  @override
  late final GeneratedColumn<String> payloadJson = GeneratedColumn<String>(
    'payload_json',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _clientUpdatedAtMeta = const VerificationMeta(
    'clientUpdatedAt',
  );
  @override
  late final GeneratedColumn<DateTime> clientUpdatedAt =
      GeneratedColumn<DateTime>(
        'client_updated_at',
        aliasedName,
        false,
        type: DriftSqlType.dateTime,
        requiredDuringInsert: true,
      );
  static const VerificationMeta _retryCountMeta = const VerificationMeta(
    'retryCount',
  );
  @override
  late final GeneratedColumn<int> retryCount = GeneratedColumn<int>(
    'retry_count',
    aliasedName,
    false,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
    defaultValue: const Constant(0),
  );
  static const VerificationMeta _lastErrorMeta = const VerificationMeta(
    'lastError',
  );
  @override
  late final GeneratedColumn<String> lastError = GeneratedColumn<String>(
    'last_error',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  @override
  List<GeneratedColumn> get $columns => [
    mutationId,
    entity,
    entityId,
    operation,
    payloadJson,
    clientUpdatedAt,
    retryCount,
    lastError,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'local_sync_outbox';
  @override
  VerificationContext validateIntegrity(
    Insertable<LocalSyncOutboxData> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('mutation_id')) {
      context.handle(
        _mutationIdMeta,
        mutationId.isAcceptableOrUnknown(data['mutation_id']!, _mutationIdMeta),
      );
    } else if (isInserting) {
      context.missing(_mutationIdMeta);
    }
    if (data.containsKey('entity')) {
      context.handle(
        _entityMeta,
        entity.isAcceptableOrUnknown(data['entity']!, _entityMeta),
      );
    } else if (isInserting) {
      context.missing(_entityMeta);
    }
    if (data.containsKey('entity_id')) {
      context.handle(
        _entityIdMeta,
        entityId.isAcceptableOrUnknown(data['entity_id']!, _entityIdMeta),
      );
    } else if (isInserting) {
      context.missing(_entityIdMeta);
    }
    if (data.containsKey('operation')) {
      context.handle(
        _operationMeta,
        operation.isAcceptableOrUnknown(data['operation']!, _operationMeta),
      );
    } else if (isInserting) {
      context.missing(_operationMeta);
    }
    if (data.containsKey('payload_json')) {
      context.handle(
        _payloadJsonMeta,
        payloadJson.isAcceptableOrUnknown(
          data['payload_json']!,
          _payloadJsonMeta,
        ),
      );
    } else if (isInserting) {
      context.missing(_payloadJsonMeta);
    }
    if (data.containsKey('client_updated_at')) {
      context.handle(
        _clientUpdatedAtMeta,
        clientUpdatedAt.isAcceptableOrUnknown(
          data['client_updated_at']!,
          _clientUpdatedAtMeta,
        ),
      );
    } else if (isInserting) {
      context.missing(_clientUpdatedAtMeta);
    }
    if (data.containsKey('retry_count')) {
      context.handle(
        _retryCountMeta,
        retryCount.isAcceptableOrUnknown(data['retry_count']!, _retryCountMeta),
      );
    }
    if (data.containsKey('last_error')) {
      context.handle(
        _lastErrorMeta,
        lastError.isAcceptableOrUnknown(data['last_error']!, _lastErrorMeta),
      );
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {mutationId};
  @override
  LocalSyncOutboxData map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return LocalSyncOutboxData(
      mutationId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}mutation_id'],
      )!,
      entity: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}entity'],
      )!,
      entityId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}entity_id'],
      )!,
      operation: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}operation'],
      )!,
      payloadJson: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}payload_json'],
      )!,
      clientUpdatedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}client_updated_at'],
      )!,
      retryCount: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}retry_count'],
      )!,
      lastError: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}last_error'],
      ),
    );
  }

  @override
  $LocalSyncOutboxTable createAlias(String alias) {
    return $LocalSyncOutboxTable(attachedDatabase, alias);
  }
}

class LocalSyncOutboxData extends DataClass
    implements Insertable<LocalSyncOutboxData> {
  final String mutationId;
  final String entity;
  final String entityId;
  final String operation;
  final String payloadJson;
  final DateTime clientUpdatedAt;
  final int retryCount;
  final String? lastError;
  const LocalSyncOutboxData({
    required this.mutationId,
    required this.entity,
    required this.entityId,
    required this.operation,
    required this.payloadJson,
    required this.clientUpdatedAt,
    required this.retryCount,
    this.lastError,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['mutation_id'] = Variable<String>(mutationId);
    map['entity'] = Variable<String>(entity);
    map['entity_id'] = Variable<String>(entityId);
    map['operation'] = Variable<String>(operation);
    map['payload_json'] = Variable<String>(payloadJson);
    map['client_updated_at'] = Variable<DateTime>(clientUpdatedAt);
    map['retry_count'] = Variable<int>(retryCount);
    if (!nullToAbsent || lastError != null) {
      map['last_error'] = Variable<String>(lastError);
    }
    return map;
  }

  LocalSyncOutboxCompanion toCompanion(bool nullToAbsent) {
    return LocalSyncOutboxCompanion(
      mutationId: Value(mutationId),
      entity: Value(entity),
      entityId: Value(entityId),
      operation: Value(operation),
      payloadJson: Value(payloadJson),
      clientUpdatedAt: Value(clientUpdatedAt),
      retryCount: Value(retryCount),
      lastError: lastError == null && nullToAbsent
          ? const Value.absent()
          : Value(lastError),
    );
  }

  factory LocalSyncOutboxData.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return LocalSyncOutboxData(
      mutationId: serializer.fromJson<String>(json['mutationId']),
      entity: serializer.fromJson<String>(json['entity']),
      entityId: serializer.fromJson<String>(json['entityId']),
      operation: serializer.fromJson<String>(json['operation']),
      payloadJson: serializer.fromJson<String>(json['payloadJson']),
      clientUpdatedAt: serializer.fromJson<DateTime>(json['clientUpdatedAt']),
      retryCount: serializer.fromJson<int>(json['retryCount']),
      lastError: serializer.fromJson<String?>(json['lastError']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'mutationId': serializer.toJson<String>(mutationId),
      'entity': serializer.toJson<String>(entity),
      'entityId': serializer.toJson<String>(entityId),
      'operation': serializer.toJson<String>(operation),
      'payloadJson': serializer.toJson<String>(payloadJson),
      'clientUpdatedAt': serializer.toJson<DateTime>(clientUpdatedAt),
      'retryCount': serializer.toJson<int>(retryCount),
      'lastError': serializer.toJson<String?>(lastError),
    };
  }

  LocalSyncOutboxData copyWith({
    String? mutationId,
    String? entity,
    String? entityId,
    String? operation,
    String? payloadJson,
    DateTime? clientUpdatedAt,
    int? retryCount,
    Value<String?> lastError = const Value.absent(),
  }) => LocalSyncOutboxData(
    mutationId: mutationId ?? this.mutationId,
    entity: entity ?? this.entity,
    entityId: entityId ?? this.entityId,
    operation: operation ?? this.operation,
    payloadJson: payloadJson ?? this.payloadJson,
    clientUpdatedAt: clientUpdatedAt ?? this.clientUpdatedAt,
    retryCount: retryCount ?? this.retryCount,
    lastError: lastError.present ? lastError.value : this.lastError,
  );
  LocalSyncOutboxData copyWithCompanion(LocalSyncOutboxCompanion data) {
    return LocalSyncOutboxData(
      mutationId: data.mutationId.present
          ? data.mutationId.value
          : this.mutationId,
      entity: data.entity.present ? data.entity.value : this.entity,
      entityId: data.entityId.present ? data.entityId.value : this.entityId,
      operation: data.operation.present ? data.operation.value : this.operation,
      payloadJson: data.payloadJson.present
          ? data.payloadJson.value
          : this.payloadJson,
      clientUpdatedAt: data.clientUpdatedAt.present
          ? data.clientUpdatedAt.value
          : this.clientUpdatedAt,
      retryCount: data.retryCount.present
          ? data.retryCount.value
          : this.retryCount,
      lastError: data.lastError.present ? data.lastError.value : this.lastError,
    );
  }

  @override
  String toString() {
    return (StringBuffer('LocalSyncOutboxData(')
          ..write('mutationId: $mutationId, ')
          ..write('entity: $entity, ')
          ..write('entityId: $entityId, ')
          ..write('operation: $operation, ')
          ..write('payloadJson: $payloadJson, ')
          ..write('clientUpdatedAt: $clientUpdatedAt, ')
          ..write('retryCount: $retryCount, ')
          ..write('lastError: $lastError')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    mutationId,
    entity,
    entityId,
    operation,
    payloadJson,
    clientUpdatedAt,
    retryCount,
    lastError,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is LocalSyncOutboxData &&
          other.mutationId == this.mutationId &&
          other.entity == this.entity &&
          other.entityId == this.entityId &&
          other.operation == this.operation &&
          other.payloadJson == this.payloadJson &&
          other.clientUpdatedAt == this.clientUpdatedAt &&
          other.retryCount == this.retryCount &&
          other.lastError == this.lastError);
}

class LocalSyncOutboxCompanion extends UpdateCompanion<LocalSyncOutboxData> {
  final Value<String> mutationId;
  final Value<String> entity;
  final Value<String> entityId;
  final Value<String> operation;
  final Value<String> payloadJson;
  final Value<DateTime> clientUpdatedAt;
  final Value<int> retryCount;
  final Value<String?> lastError;
  final Value<int> rowid;
  const LocalSyncOutboxCompanion({
    this.mutationId = const Value.absent(),
    this.entity = const Value.absent(),
    this.entityId = const Value.absent(),
    this.operation = const Value.absent(),
    this.payloadJson = const Value.absent(),
    this.clientUpdatedAt = const Value.absent(),
    this.retryCount = const Value.absent(),
    this.lastError = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  LocalSyncOutboxCompanion.insert({
    required String mutationId,
    required String entity,
    required String entityId,
    required String operation,
    required String payloadJson,
    required DateTime clientUpdatedAt,
    this.retryCount = const Value.absent(),
    this.lastError = const Value.absent(),
    this.rowid = const Value.absent(),
  }) : mutationId = Value(mutationId),
       entity = Value(entity),
       entityId = Value(entityId),
       operation = Value(operation),
       payloadJson = Value(payloadJson),
       clientUpdatedAt = Value(clientUpdatedAt);
  static Insertable<LocalSyncOutboxData> custom({
    Expression<String>? mutationId,
    Expression<String>? entity,
    Expression<String>? entityId,
    Expression<String>? operation,
    Expression<String>? payloadJson,
    Expression<DateTime>? clientUpdatedAt,
    Expression<int>? retryCount,
    Expression<String>? lastError,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (mutationId != null) 'mutation_id': mutationId,
      if (entity != null) 'entity': entity,
      if (entityId != null) 'entity_id': entityId,
      if (operation != null) 'operation': operation,
      if (payloadJson != null) 'payload_json': payloadJson,
      if (clientUpdatedAt != null) 'client_updated_at': clientUpdatedAt,
      if (retryCount != null) 'retry_count': retryCount,
      if (lastError != null) 'last_error': lastError,
      if (rowid != null) 'rowid': rowid,
    });
  }

  LocalSyncOutboxCompanion copyWith({
    Value<String>? mutationId,
    Value<String>? entity,
    Value<String>? entityId,
    Value<String>? operation,
    Value<String>? payloadJson,
    Value<DateTime>? clientUpdatedAt,
    Value<int>? retryCount,
    Value<String?>? lastError,
    Value<int>? rowid,
  }) {
    return LocalSyncOutboxCompanion(
      mutationId: mutationId ?? this.mutationId,
      entity: entity ?? this.entity,
      entityId: entityId ?? this.entityId,
      operation: operation ?? this.operation,
      payloadJson: payloadJson ?? this.payloadJson,
      clientUpdatedAt: clientUpdatedAt ?? this.clientUpdatedAt,
      retryCount: retryCount ?? this.retryCount,
      lastError: lastError ?? this.lastError,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (mutationId.present) {
      map['mutation_id'] = Variable<String>(mutationId.value);
    }
    if (entity.present) {
      map['entity'] = Variable<String>(entity.value);
    }
    if (entityId.present) {
      map['entity_id'] = Variable<String>(entityId.value);
    }
    if (operation.present) {
      map['operation'] = Variable<String>(operation.value);
    }
    if (payloadJson.present) {
      map['payload_json'] = Variable<String>(payloadJson.value);
    }
    if (clientUpdatedAt.present) {
      map['client_updated_at'] = Variable<DateTime>(clientUpdatedAt.value);
    }
    if (retryCount.present) {
      map['retry_count'] = Variable<int>(retryCount.value);
    }
    if (lastError.present) {
      map['last_error'] = Variable<String>(lastError.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('LocalSyncOutboxCompanion(')
          ..write('mutationId: $mutationId, ')
          ..write('entity: $entity, ')
          ..write('entityId: $entityId, ')
          ..write('operation: $operation, ')
          ..write('payloadJson: $payloadJson, ')
          ..write('clientUpdatedAt: $clientUpdatedAt, ')
          ..write('retryCount: $retryCount, ')
          ..write('lastError: $lastError, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

abstract class _$AppDatabase extends GeneratedDatabase {
  _$AppDatabase(QueryExecutor e) : super(e);
  $AppDatabaseManager get managers => $AppDatabaseManager(this);
  late final $LocalUsersTable localUsers = $LocalUsersTable(this);
  late final $LocalConsentsTable localConsents = $LocalConsentsTable(this);
  late final $LocalCoupleLinksTable localCoupleLinks = $LocalCoupleLinksTable(
    this,
  );
  late final $LocalSharePermissionsTable localSharePermissions =
      $LocalSharePermissionsTable(this);
  late final $LocalCyclesTable localCycles = $LocalCyclesTable(this);
  late final $LocalContraceptivesTable localContraceptives =
      $LocalContraceptivesTable(this);
  late final $LocalDailyLogsTable localDailyLogs = $LocalDailyLogsTable(this);
  late final $LocalPrivateNotesTable localPrivateNotes =
      $LocalPrivateNotesTable(this);
  late final $LocalSyncOutboxTable localSyncOutbox = $LocalSyncOutboxTable(
    this,
  );
  @override
  Iterable<TableInfo<Table, Object?>> get allTables =>
      allSchemaEntities.whereType<TableInfo<Table, Object?>>();
  @override
  List<DatabaseSchemaEntity> get allSchemaEntities => [
    localUsers,
    localConsents,
    localCoupleLinks,
    localSharePermissions,
    localCycles,
    localContraceptives,
    localDailyLogs,
    localPrivateNotes,
    localSyncOutbox,
  ];
}

typedef $$LocalUsersTableCreateCompanionBuilder = LocalUsersCompanion Function({
  required String id,
  required String nome,
  required String email,
  required DateTime nascimento,
  required String perfil,
  Value<bool> modoDiscreto,
  Value<DateTime> createdAt,
  Value<DateTime> updatedAt,
  Value<DateTime?> deletedAt,
  Value<int> rowid,
});
typedef $$LocalUsersTableUpdateCompanionBuilder = LocalUsersCompanion Function({
  Value<String> id,
  Value<String> nome,
  Value<String> email,
  Value<DateTime> nascimento,
  Value<String> perfil,
  Value<bool> modoDiscreto,
  Value<DateTime> createdAt,
  Value<DateTime> updatedAt,
  Value<DateTime?> deletedAt,
  Value<int> rowid,
});

class $$LocalUsersTableFilterComposer
    extends Composer<_$AppDatabase, $LocalUsersTable> {
  $$LocalUsersTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get nome => $composableBuilder(
    column: $table.nome,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get email => $composableBuilder(
    column: $table.email,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get nascimento => $composableBuilder(
    column: $table.nascimento,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get perfil => $composableBuilder(
    column: $table.perfil,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<bool> get modoDiscreto => $composableBuilder(
    column: $table.modoDiscreto,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get deletedAt => $composableBuilder(
    column: $table.deletedAt,
    builder: (column) => ColumnFilters(column),
  );
}

class $$LocalUsersTableOrderingComposer
    extends Composer<_$AppDatabase, $LocalUsersTable> {
  $$LocalUsersTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get nome => $composableBuilder(
    column: $table.nome,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get email => $composableBuilder(
    column: $table.email,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get nascimento => $composableBuilder(
    column: $table.nascimento,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get perfil => $composableBuilder(
    column: $table.perfil,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<bool> get modoDiscreto => $composableBuilder(
    column: $table.modoDiscreto,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get deletedAt => $composableBuilder(
    column: $table.deletedAt,
    builder: (column) => ColumnOrderings(column),
  );
}

class $$LocalUsersTableAnnotationComposer
    extends Composer<_$AppDatabase, $LocalUsersTable> {
  $$LocalUsersTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get nome =>
      $composableBuilder(column: $table.nome, builder: (column) => column);

  GeneratedColumn<String> get email =>
      $composableBuilder(column: $table.email, builder: (column) => column);

  GeneratedColumn<DateTime> get nascimento => $composableBuilder(
    column: $table.nascimento,
    builder: (column) => column,
  );

  GeneratedColumn<String> get perfil =>
      $composableBuilder(column: $table.perfil, builder: (column) => column);

  GeneratedColumn<bool> get modoDiscreto => $composableBuilder(
    column: $table.modoDiscreto,
    builder: (column) => column,
  );

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);

  GeneratedColumn<DateTime> get deletedAt =>
      $composableBuilder(column: $table.deletedAt, builder: (column) => column);
}

class $$LocalUsersTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $LocalUsersTable,
          LocalUser,
          $$LocalUsersTableFilterComposer,
          $$LocalUsersTableOrderingComposer,
          $$LocalUsersTableAnnotationComposer,
          $$LocalUsersTableCreateCompanionBuilder,
          $$LocalUsersTableUpdateCompanionBuilder,
          (
            LocalUser,
            BaseReferences<_$AppDatabase, $LocalUsersTable, LocalUser>,
          ),
          LocalUser,
          PrefetchHooks Function()
        > {
  $$LocalUsersTableTableManager(_$AppDatabase db, $LocalUsersTable table)
    : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$LocalUsersTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$LocalUsersTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$LocalUsersTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> nome = const Value.absent(),
                Value<String> email = const Value.absent(),
                Value<DateTime> nascimento = const Value.absent(),
                Value<String> perfil = const Value.absent(),
                Value<bool> modoDiscreto = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<DateTime?> deletedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalUsersCompanion(
                id: id,
                nome: nome,
                email: email,
                nascimento: nascimento,
                perfil: perfil,
                modoDiscreto: modoDiscreto,
                createdAt: createdAt,
                updatedAt: updatedAt,
                deletedAt: deletedAt,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                required String nome,
                required String email,
                required DateTime nascimento,
                required String perfil,
                Value<bool> modoDiscreto = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<DateTime?> deletedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalUsersCompanion.insert(
                id: id,
                nome: nome,
                email: email,
                nascimento: nascimento,
                perfil: perfil,
                modoDiscreto: modoDiscreto,
                createdAt: createdAt,
                updatedAt: updatedAt,
                deletedAt: deletedAt,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$LocalUsersTable, LocalUser>(table),
                  BaseReferences<_$AppDatabase, $LocalUsersTable, LocalUser>(
                    db,
                    table,
                    e,
                  ),
                ),
              )
              .toList(),
          prefetchHooksCallback: null,
        ),
      );
}

typedef $$LocalUsersTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $LocalUsersTable,
      LocalUser,
      $$LocalUsersTableFilterComposer,
      $$LocalUsersTableOrderingComposer,
      $$LocalUsersTableAnnotationComposer,
      $$LocalUsersTableCreateCompanionBuilder,
      $$LocalUsersTableUpdateCompanionBuilder,
      (LocalUser, BaseReferences<_$AppDatabase, $LocalUsersTable, LocalUser>),
      LocalUser,
      PrefetchHooks Function()
    >;
typedef $$LocalConsentsTableCreateCompanionBuilder =
    LocalConsentsCompanion Function({
      required String id,
      required String userId,
      required String versao,
      required String escopo,
      required DateTime aceitoEm,
      Value<DateTime> createdAt,
      Value<DateTime> updatedAt,
      Value<DateTime?> deletedAt,
      Value<int> rowid,
    });
typedef $$LocalConsentsTableUpdateCompanionBuilder =
    LocalConsentsCompanion Function({
      Value<String> id,
      Value<String> userId,
      Value<String> versao,
      Value<String> escopo,
      Value<DateTime> aceitoEm,
      Value<DateTime> createdAt,
      Value<DateTime> updatedAt,
      Value<DateTime?> deletedAt,
      Value<int> rowid,
    });

class $$LocalConsentsTableFilterComposer
    extends Composer<_$AppDatabase, $LocalConsentsTable> {
  $$LocalConsentsTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get userId => $composableBuilder(
    column: $table.userId,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get versao => $composableBuilder(
    column: $table.versao,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get escopo => $composableBuilder(
    column: $table.escopo,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get aceitoEm => $composableBuilder(
    column: $table.aceitoEm,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get deletedAt => $composableBuilder(
    column: $table.deletedAt,
    builder: (column) => ColumnFilters(column),
  );
}

class $$LocalConsentsTableOrderingComposer
    extends Composer<_$AppDatabase, $LocalConsentsTable> {
  $$LocalConsentsTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get userId => $composableBuilder(
    column: $table.userId,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get versao => $composableBuilder(
    column: $table.versao,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get escopo => $composableBuilder(
    column: $table.escopo,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get aceitoEm => $composableBuilder(
    column: $table.aceitoEm,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get deletedAt => $composableBuilder(
    column: $table.deletedAt,
    builder: (column) => ColumnOrderings(column),
  );
}

class $$LocalConsentsTableAnnotationComposer
    extends Composer<_$AppDatabase, $LocalConsentsTable> {
  $$LocalConsentsTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get userId =>
      $composableBuilder(column: $table.userId, builder: (column) => column);

  GeneratedColumn<String> get versao =>
      $composableBuilder(column: $table.versao, builder: (column) => column);

  GeneratedColumn<String> get escopo =>
      $composableBuilder(column: $table.escopo, builder: (column) => column);

  GeneratedColumn<DateTime> get aceitoEm =>
      $composableBuilder(column: $table.aceitoEm, builder: (column) => column);

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);

  GeneratedColumn<DateTime> get deletedAt =>
      $composableBuilder(column: $table.deletedAt, builder: (column) => column);
}

class $$LocalConsentsTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $LocalConsentsTable,
          LocalConsent,
          $$LocalConsentsTableFilterComposer,
          $$LocalConsentsTableOrderingComposer,
          $$LocalConsentsTableAnnotationComposer,
          $$LocalConsentsTableCreateCompanionBuilder,
          $$LocalConsentsTableUpdateCompanionBuilder,
          (
            LocalConsent,
            BaseReferences<_$AppDatabase, $LocalConsentsTable, LocalConsent>,
          ),
          LocalConsent,
          PrefetchHooks Function()
        > {
  $$LocalConsentsTableTableManager(_$AppDatabase db, $LocalConsentsTable table)
    : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$LocalConsentsTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$LocalConsentsTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$LocalConsentsTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> userId = const Value.absent(),
                Value<String> versao = const Value.absent(),
                Value<String> escopo = const Value.absent(),
                Value<DateTime> aceitoEm = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<DateTime?> deletedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalConsentsCompanion(
                id: id,
                userId: userId,
                versao: versao,
                escopo: escopo,
                aceitoEm: aceitoEm,
                createdAt: createdAt,
                updatedAt: updatedAt,
                deletedAt: deletedAt,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                required String userId,
                required String versao,
                required String escopo,
                required DateTime aceitoEm,
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<DateTime?> deletedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalConsentsCompanion.insert(
                id: id,
                userId: userId,
                versao: versao,
                escopo: escopo,
                aceitoEm: aceitoEm,
                createdAt: createdAt,
                updatedAt: updatedAt,
                deletedAt: deletedAt,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$LocalConsentsTable, LocalConsent>(table),
                  BaseReferences<
                    _$AppDatabase,
                    $LocalConsentsTable,
                    LocalConsent
                  >(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback: null,
        ),
      );
}

typedef $$LocalConsentsTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $LocalConsentsTable,
      LocalConsent,
      $$LocalConsentsTableFilterComposer,
      $$LocalConsentsTableOrderingComposer,
      $$LocalConsentsTableAnnotationComposer,
      $$LocalConsentsTableCreateCompanionBuilder,
      $$LocalConsentsTableUpdateCompanionBuilder,
      (
        LocalConsent,
        BaseReferences<_$AppDatabase, $LocalConsentsTable, LocalConsent>,
      ),
      LocalConsent,
      PrefetchHooks Function()
    >;
typedef $$LocalCoupleLinksTableCreateCompanionBuilder =
    LocalCoupleLinksCompanion Function({
      required String id,
      required String ownerId,
      required String partnerId,
      Value<String> status,
      Value<DateTime?> pausedAt,
      Value<DateTime> createdAt,
      Value<DateTime> updatedAt,
      Value<DateTime?> deletedAt,
      Value<int> rowid,
    });
typedef $$LocalCoupleLinksTableUpdateCompanionBuilder =
    LocalCoupleLinksCompanion Function({
      Value<String> id,
      Value<String> ownerId,
      Value<String> partnerId,
      Value<String> status,
      Value<DateTime?> pausedAt,
      Value<DateTime> createdAt,
      Value<DateTime> updatedAt,
      Value<DateTime?> deletedAt,
      Value<int> rowid,
    });

class $$LocalCoupleLinksTableFilterComposer
    extends Composer<_$AppDatabase, $LocalCoupleLinksTable> {
  $$LocalCoupleLinksTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get ownerId => $composableBuilder(
    column: $table.ownerId,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get partnerId => $composableBuilder(
    column: $table.partnerId,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get status => $composableBuilder(
    column: $table.status,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get pausedAt => $composableBuilder(
    column: $table.pausedAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get deletedAt => $composableBuilder(
    column: $table.deletedAt,
    builder: (column) => ColumnFilters(column),
  );
}

class $$LocalCoupleLinksTableOrderingComposer
    extends Composer<_$AppDatabase, $LocalCoupleLinksTable> {
  $$LocalCoupleLinksTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get ownerId => $composableBuilder(
    column: $table.ownerId,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get partnerId => $composableBuilder(
    column: $table.partnerId,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get status => $composableBuilder(
    column: $table.status,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get pausedAt => $composableBuilder(
    column: $table.pausedAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get deletedAt => $composableBuilder(
    column: $table.deletedAt,
    builder: (column) => ColumnOrderings(column),
  );
}

class $$LocalCoupleLinksTableAnnotationComposer
    extends Composer<_$AppDatabase, $LocalCoupleLinksTable> {
  $$LocalCoupleLinksTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get ownerId =>
      $composableBuilder(column: $table.ownerId, builder: (column) => column);

  GeneratedColumn<String> get partnerId =>
      $composableBuilder(column: $table.partnerId, builder: (column) => column);

  GeneratedColumn<String> get status =>
      $composableBuilder(column: $table.status, builder: (column) => column);

  GeneratedColumn<DateTime> get pausedAt =>
      $composableBuilder(column: $table.pausedAt, builder: (column) => column);

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);

  GeneratedColumn<DateTime> get deletedAt =>
      $composableBuilder(column: $table.deletedAt, builder: (column) => column);
}

class $$LocalCoupleLinksTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $LocalCoupleLinksTable,
          LocalCoupleLink,
          $$LocalCoupleLinksTableFilterComposer,
          $$LocalCoupleLinksTableOrderingComposer,
          $$LocalCoupleLinksTableAnnotationComposer,
          $$LocalCoupleLinksTableCreateCompanionBuilder,
          $$LocalCoupleLinksTableUpdateCompanionBuilder,
          (
            LocalCoupleLink,
            BaseReferences<
              _$AppDatabase,
              $LocalCoupleLinksTable,
              LocalCoupleLink
            >,
          ),
          LocalCoupleLink,
          PrefetchHooks Function()
        > {
  $$LocalCoupleLinksTableTableManager(
    _$AppDatabase db,
    $LocalCoupleLinksTable table,
  ) : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$LocalCoupleLinksTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$LocalCoupleLinksTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$LocalCoupleLinksTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> ownerId = const Value.absent(),
                Value<String> partnerId = const Value.absent(),
                Value<String> status = const Value.absent(),
                Value<DateTime?> pausedAt = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<DateTime?> deletedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalCoupleLinksCompanion(
                id: id,
                ownerId: ownerId,
                partnerId: partnerId,
                status: status,
                pausedAt: pausedAt,
                createdAt: createdAt,
                updatedAt: updatedAt,
                deletedAt: deletedAt,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                required String ownerId,
                required String partnerId,
                Value<String> status = const Value.absent(),
                Value<DateTime?> pausedAt = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<DateTime?> deletedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalCoupleLinksCompanion.insert(
                id: id,
                ownerId: ownerId,
                partnerId: partnerId,
                status: status,
                pausedAt: pausedAt,
                createdAt: createdAt,
                updatedAt: updatedAt,
                deletedAt: deletedAt,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$LocalCoupleLinksTable, LocalCoupleLink>(table),
                  BaseReferences<
                    _$AppDatabase,
                    $LocalCoupleLinksTable,
                    LocalCoupleLink
                  >(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback: null,
        ),
      );
}

typedef $$LocalCoupleLinksTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $LocalCoupleLinksTable,
      LocalCoupleLink,
      $$LocalCoupleLinksTableFilterComposer,
      $$LocalCoupleLinksTableOrderingComposer,
      $$LocalCoupleLinksTableAnnotationComposer,
      $$LocalCoupleLinksTableCreateCompanionBuilder,
      $$LocalCoupleLinksTableUpdateCompanionBuilder,
      (
        LocalCoupleLink,
        BaseReferences<_$AppDatabase, $LocalCoupleLinksTable, LocalCoupleLink>,
      ),
      LocalCoupleLink,
      PrefetchHooks Function()
    >;
typedef $$LocalSharePermissionsTableCreateCompanionBuilder =
    LocalSharePermissionsCompanion Function({
      required String linkId,
      required String categoria,
      Value<bool> liberado,
      Value<DateTime> updatedAt,
      Value<DateTime?> deletedAt,
      Value<int> rowid,
    });
typedef $$LocalSharePermissionsTableUpdateCompanionBuilder =
    LocalSharePermissionsCompanion Function({
      Value<String> linkId,
      Value<String> categoria,
      Value<bool> liberado,
      Value<DateTime> updatedAt,
      Value<DateTime?> deletedAt,
      Value<int> rowid,
    });

class $$LocalSharePermissionsTableFilterComposer
    extends Composer<_$AppDatabase, $LocalSharePermissionsTable> {
  $$LocalSharePermissionsTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get linkId => $composableBuilder(
    column: $table.linkId,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get categoria => $composableBuilder(
    column: $table.categoria,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<bool> get liberado => $composableBuilder(
    column: $table.liberado,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get deletedAt => $composableBuilder(
    column: $table.deletedAt,
    builder: (column) => ColumnFilters(column),
  );
}

class $$LocalSharePermissionsTableOrderingComposer
    extends Composer<_$AppDatabase, $LocalSharePermissionsTable> {
  $$LocalSharePermissionsTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get linkId => $composableBuilder(
    column: $table.linkId,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get categoria => $composableBuilder(
    column: $table.categoria,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<bool> get liberado => $composableBuilder(
    column: $table.liberado,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get deletedAt => $composableBuilder(
    column: $table.deletedAt,
    builder: (column) => ColumnOrderings(column),
  );
}

class $$LocalSharePermissionsTableAnnotationComposer
    extends Composer<_$AppDatabase, $LocalSharePermissionsTable> {
  $$LocalSharePermissionsTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get linkId =>
      $composableBuilder(column: $table.linkId, builder: (column) => column);

  GeneratedColumn<String> get categoria =>
      $composableBuilder(column: $table.categoria, builder: (column) => column);

  GeneratedColumn<bool> get liberado =>
      $composableBuilder(column: $table.liberado, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);

  GeneratedColumn<DateTime> get deletedAt =>
      $composableBuilder(column: $table.deletedAt, builder: (column) => column);
}

class $$LocalSharePermissionsTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $LocalSharePermissionsTable,
          LocalSharePermission,
          $$LocalSharePermissionsTableFilterComposer,
          $$LocalSharePermissionsTableOrderingComposer,
          $$LocalSharePermissionsTableAnnotationComposer,
          $$LocalSharePermissionsTableCreateCompanionBuilder,
          $$LocalSharePermissionsTableUpdateCompanionBuilder,
          (
            LocalSharePermission,
            BaseReferences<
              _$AppDatabase,
              $LocalSharePermissionsTable,
              LocalSharePermission
            >,
          ),
          LocalSharePermission,
          PrefetchHooks Function()
        > {
  $$LocalSharePermissionsTableTableManager(
    _$AppDatabase db,
    $LocalSharePermissionsTable table,
  ) : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$LocalSharePermissionsTableFilterComposer(
                $db: db,
                $table: table,
              ),
          createOrderingComposer: () =>
              $$LocalSharePermissionsTableOrderingComposer(
                $db: db,
                $table: table,
              ),
          createComputedFieldComposer: () =>
              $$LocalSharePermissionsTableAnnotationComposer(
                $db: db,
                $table: table,
              ),
          updateCompanionCallback:
              ({
                Value<String> linkId = const Value.absent(),
                Value<String> categoria = const Value.absent(),
                Value<bool> liberado = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<DateTime?> deletedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalSharePermissionsCompanion(
                linkId: linkId,
                categoria: categoria,
                liberado: liberado,
                updatedAt: updatedAt,
                deletedAt: deletedAt,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String linkId,
                required String categoria,
                Value<bool> liberado = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<DateTime?> deletedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalSharePermissionsCompanion.insert(
                linkId: linkId,
                categoria: categoria,
                liberado: liberado,
                updatedAt: updatedAt,
                deletedAt: deletedAt,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<
                    $LocalSharePermissionsTable,
                    LocalSharePermission
                  >(table),
                  BaseReferences<
                    _$AppDatabase,
                    $LocalSharePermissionsTable,
                    LocalSharePermission
                  >(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback: null,
        ),
      );
}

typedef $$LocalSharePermissionsTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $LocalSharePermissionsTable,
      LocalSharePermission,
      $$LocalSharePermissionsTableFilterComposer,
      $$LocalSharePermissionsTableOrderingComposer,
      $$LocalSharePermissionsTableAnnotationComposer,
      $$LocalSharePermissionsTableCreateCompanionBuilder,
      $$LocalSharePermissionsTableUpdateCompanionBuilder,
      (
        LocalSharePermission,
        BaseReferences<
          _$AppDatabase,
          $LocalSharePermissionsTable,
          LocalSharePermission
        >,
      ),
      LocalSharePermission,
      PrefetchHooks Function()
    >;
typedef $$LocalCyclesTableCreateCompanionBuilder =
    LocalCyclesCompanion Function({
      required String id,
      required String ownerId,
      required DateTime inicio,
      Value<DateTime?> fim,
      Value<String?> fluxoMedio,
      Value<String?> cor,
      Value<bool?> coagulos,
      Value<DateTime> createdAt,
      Value<DateTime> updatedAt,
      Value<DateTime?> deletedAt,
      Value<int> rowid,
    });
typedef $$LocalCyclesTableUpdateCompanionBuilder =
    LocalCyclesCompanion Function({
      Value<String> id,
      Value<String> ownerId,
      Value<DateTime> inicio,
      Value<DateTime?> fim,
      Value<String?> fluxoMedio,
      Value<String?> cor,
      Value<bool?> coagulos,
      Value<DateTime> createdAt,
      Value<DateTime> updatedAt,
      Value<DateTime?> deletedAt,
      Value<int> rowid,
    });

class $$LocalCyclesTableFilterComposer
    extends Composer<_$AppDatabase, $LocalCyclesTable> {
  $$LocalCyclesTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get ownerId => $composableBuilder(
    column: $table.ownerId,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get inicio => $composableBuilder(
    column: $table.inicio,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get fim => $composableBuilder(
    column: $table.fim,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get fluxoMedio => $composableBuilder(
    column: $table.fluxoMedio,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get cor => $composableBuilder(
    column: $table.cor,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<bool> get coagulos => $composableBuilder(
    column: $table.coagulos,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get deletedAt => $composableBuilder(
    column: $table.deletedAt,
    builder: (column) => ColumnFilters(column),
  );
}

class $$LocalCyclesTableOrderingComposer
    extends Composer<_$AppDatabase, $LocalCyclesTable> {
  $$LocalCyclesTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get ownerId => $composableBuilder(
    column: $table.ownerId,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get inicio => $composableBuilder(
    column: $table.inicio,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get fim => $composableBuilder(
    column: $table.fim,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get fluxoMedio => $composableBuilder(
    column: $table.fluxoMedio,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get cor => $composableBuilder(
    column: $table.cor,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<bool> get coagulos => $composableBuilder(
    column: $table.coagulos,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get deletedAt => $composableBuilder(
    column: $table.deletedAt,
    builder: (column) => ColumnOrderings(column),
  );
}

class $$LocalCyclesTableAnnotationComposer
    extends Composer<_$AppDatabase, $LocalCyclesTable> {
  $$LocalCyclesTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get ownerId =>
      $composableBuilder(column: $table.ownerId, builder: (column) => column);

  GeneratedColumn<DateTime> get inicio =>
      $composableBuilder(column: $table.inicio, builder: (column) => column);

  GeneratedColumn<DateTime> get fim =>
      $composableBuilder(column: $table.fim, builder: (column) => column);

  GeneratedColumn<String> get fluxoMedio => $composableBuilder(
    column: $table.fluxoMedio,
    builder: (column) => column,
  );

  GeneratedColumn<String> get cor =>
      $composableBuilder(column: $table.cor, builder: (column) => column);

  GeneratedColumn<bool> get coagulos =>
      $composableBuilder(column: $table.coagulos, builder: (column) => column);

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);

  GeneratedColumn<DateTime> get deletedAt =>
      $composableBuilder(column: $table.deletedAt, builder: (column) => column);
}

class $$LocalCyclesTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $LocalCyclesTable,
          LocalCycle,
          $$LocalCyclesTableFilterComposer,
          $$LocalCyclesTableOrderingComposer,
          $$LocalCyclesTableAnnotationComposer,
          $$LocalCyclesTableCreateCompanionBuilder,
          $$LocalCyclesTableUpdateCompanionBuilder,
          (
            LocalCycle,
            BaseReferences<_$AppDatabase, $LocalCyclesTable, LocalCycle>,
          ),
          LocalCycle,
          PrefetchHooks Function()
        > {
  $$LocalCyclesTableTableManager(_$AppDatabase db, $LocalCyclesTable table)
    : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$LocalCyclesTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$LocalCyclesTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$LocalCyclesTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> ownerId = const Value.absent(),
                Value<DateTime> inicio = const Value.absent(),
                Value<DateTime?> fim = const Value.absent(),
                Value<String?> fluxoMedio = const Value.absent(),
                Value<String?> cor = const Value.absent(),
                Value<bool?> coagulos = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<DateTime?> deletedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalCyclesCompanion(
                id: id,
                ownerId: ownerId,
                inicio: inicio,
                fim: fim,
                fluxoMedio: fluxoMedio,
                cor: cor,
                coagulos: coagulos,
                createdAt: createdAt,
                updatedAt: updatedAt,
                deletedAt: deletedAt,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                required String ownerId,
                required DateTime inicio,
                Value<DateTime?> fim = const Value.absent(),
                Value<String?> fluxoMedio = const Value.absent(),
                Value<String?> cor = const Value.absent(),
                Value<bool?> coagulos = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<DateTime?> deletedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalCyclesCompanion.insert(
                id: id,
                ownerId: ownerId,
                inicio: inicio,
                fim: fim,
                fluxoMedio: fluxoMedio,
                cor: cor,
                coagulos: coagulos,
                createdAt: createdAt,
                updatedAt: updatedAt,
                deletedAt: deletedAt,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$LocalCyclesTable, LocalCycle>(table),
                  BaseReferences<_$AppDatabase, $LocalCyclesTable, LocalCycle>(
                    db,
                    table,
                    e,
                  ),
                ),
              )
              .toList(),
          prefetchHooksCallback: null,
        ),
      );
}

typedef $$LocalCyclesTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $LocalCyclesTable,
      LocalCycle,
      $$LocalCyclesTableFilterComposer,
      $$LocalCyclesTableOrderingComposer,
      $$LocalCyclesTableAnnotationComposer,
      $$LocalCyclesTableCreateCompanionBuilder,
      $$LocalCyclesTableUpdateCompanionBuilder,
      (
        LocalCycle,
        BaseReferences<_$AppDatabase, $LocalCyclesTable, LocalCycle>,
      ),
      LocalCycle,
      PrefetchHooks Function()
    >;
typedef $$LocalContraceptivesTableCreateCompanionBuilder =
    LocalContraceptivesCompanion Function({
      required String id,
      required String ownerId,
      required String tipo,
      Value<bool> suprimeOvulacao,
      required DateTime inicio,
      Value<DateTime?> fim,
      Value<DateTime> createdAt,
      Value<DateTime> updatedAt,
      Value<DateTime?> deletedAt,
      Value<int> rowid,
    });
typedef $$LocalContraceptivesTableUpdateCompanionBuilder =
    LocalContraceptivesCompanion Function({
      Value<String> id,
      Value<String> ownerId,
      Value<String> tipo,
      Value<bool> suprimeOvulacao,
      Value<DateTime> inicio,
      Value<DateTime?> fim,
      Value<DateTime> createdAt,
      Value<DateTime> updatedAt,
      Value<DateTime?> deletedAt,
      Value<int> rowid,
    });

class $$LocalContraceptivesTableFilterComposer
    extends Composer<_$AppDatabase, $LocalContraceptivesTable> {
  $$LocalContraceptivesTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get ownerId => $composableBuilder(
    column: $table.ownerId,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get tipo => $composableBuilder(
    column: $table.tipo,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<bool> get suprimeOvulacao => $composableBuilder(
    column: $table.suprimeOvulacao,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get inicio => $composableBuilder(
    column: $table.inicio,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get fim => $composableBuilder(
    column: $table.fim,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get deletedAt => $composableBuilder(
    column: $table.deletedAt,
    builder: (column) => ColumnFilters(column),
  );
}

class $$LocalContraceptivesTableOrderingComposer
    extends Composer<_$AppDatabase, $LocalContraceptivesTable> {
  $$LocalContraceptivesTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get ownerId => $composableBuilder(
    column: $table.ownerId,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get tipo => $composableBuilder(
    column: $table.tipo,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<bool> get suprimeOvulacao => $composableBuilder(
    column: $table.suprimeOvulacao,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get inicio => $composableBuilder(
    column: $table.inicio,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get fim => $composableBuilder(
    column: $table.fim,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get deletedAt => $composableBuilder(
    column: $table.deletedAt,
    builder: (column) => ColumnOrderings(column),
  );
}

class $$LocalContraceptivesTableAnnotationComposer
    extends Composer<_$AppDatabase, $LocalContraceptivesTable> {
  $$LocalContraceptivesTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get ownerId =>
      $composableBuilder(column: $table.ownerId, builder: (column) => column);

  GeneratedColumn<String> get tipo =>
      $composableBuilder(column: $table.tipo, builder: (column) => column);

  GeneratedColumn<bool> get suprimeOvulacao => $composableBuilder(
    column: $table.suprimeOvulacao,
    builder: (column) => column,
  );

  GeneratedColumn<DateTime> get inicio =>
      $composableBuilder(column: $table.inicio, builder: (column) => column);

  GeneratedColumn<DateTime> get fim =>
      $composableBuilder(column: $table.fim, builder: (column) => column);

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);

  GeneratedColumn<DateTime> get deletedAt =>
      $composableBuilder(column: $table.deletedAt, builder: (column) => column);
}

class $$LocalContraceptivesTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $LocalContraceptivesTable,
          LocalContraceptive,
          $$LocalContraceptivesTableFilterComposer,
          $$LocalContraceptivesTableOrderingComposer,
          $$LocalContraceptivesTableAnnotationComposer,
          $$LocalContraceptivesTableCreateCompanionBuilder,
          $$LocalContraceptivesTableUpdateCompanionBuilder,
          (
            LocalContraceptive,
            BaseReferences<
              _$AppDatabase,
              $LocalContraceptivesTable,
              LocalContraceptive
            >,
          ),
          LocalContraceptive,
          PrefetchHooks Function()
        > {
  $$LocalContraceptivesTableTableManager(
    _$AppDatabase db,
    $LocalContraceptivesTable table,
  ) : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$LocalContraceptivesTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$LocalContraceptivesTableOrderingComposer(
                $db: db,
                $table: table,
              ),
          createComputedFieldComposer: () =>
              $$LocalContraceptivesTableAnnotationComposer(
                $db: db,
                $table: table,
              ),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> ownerId = const Value.absent(),
                Value<String> tipo = const Value.absent(),
                Value<bool> suprimeOvulacao = const Value.absent(),
                Value<DateTime> inicio = const Value.absent(),
                Value<DateTime?> fim = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<DateTime?> deletedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalContraceptivesCompanion(
                id: id,
                ownerId: ownerId,
                tipo: tipo,
                suprimeOvulacao: suprimeOvulacao,
                inicio: inicio,
                fim: fim,
                createdAt: createdAt,
                updatedAt: updatedAt,
                deletedAt: deletedAt,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                required String ownerId,
                required String tipo,
                Value<bool> suprimeOvulacao = const Value.absent(),
                required DateTime inicio,
                Value<DateTime?> fim = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<DateTime?> deletedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalContraceptivesCompanion.insert(
                id: id,
                ownerId: ownerId,
                tipo: tipo,
                suprimeOvulacao: suprimeOvulacao,
                inicio: inicio,
                fim: fim,
                createdAt: createdAt,
                updatedAt: updatedAt,
                deletedAt: deletedAt,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$LocalContraceptivesTable, LocalContraceptive>(
                    table,
                  ),
                  BaseReferences<
                    _$AppDatabase,
                    $LocalContraceptivesTable,
                    LocalContraceptive
                  >(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback: null,
        ),
      );
}

typedef $$LocalContraceptivesTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $LocalContraceptivesTable,
      LocalContraceptive,
      $$LocalContraceptivesTableFilterComposer,
      $$LocalContraceptivesTableOrderingComposer,
      $$LocalContraceptivesTableAnnotationComposer,
      $$LocalContraceptivesTableCreateCompanionBuilder,
      $$LocalContraceptivesTableUpdateCompanionBuilder,
      (
        LocalContraceptive,
        BaseReferences<
          _$AppDatabase,
          $LocalContraceptivesTable,
          LocalContraceptive
        >,
      ),
      LocalContraceptive,
      PrefetchHooks Function()
    >;
typedef $$LocalDailyLogsTableCreateCompanionBuilder =
    LocalDailyLogsCompanion Function({
      required String id,
      required String ownerId,
      required DateTime data,
      Value<String> humorJson,
      Value<int?> humorIntensidade,
      Value<String> doresJson,
      Value<String> sensacoesJson,
      Value<String?> desejo,
      Value<String> vontadesJson,
      Value<double?> tempBasal,
      Value<String?> testeLh,
      Value<double?> pesoKg,
      Value<String> medicamentosJson,
      Value<DateTime> createdAt,
      Value<DateTime> updatedAt,
      Value<DateTime?> deletedAt,
      Value<int> rowid,
    });
typedef $$LocalDailyLogsTableUpdateCompanionBuilder =
    LocalDailyLogsCompanion Function({
      Value<String> id,
      Value<String> ownerId,
      Value<DateTime> data,
      Value<String> humorJson,
      Value<int?> humorIntensidade,
      Value<String> doresJson,
      Value<String> sensacoesJson,
      Value<String?> desejo,
      Value<String> vontadesJson,
      Value<double?> tempBasal,
      Value<String?> testeLh,
      Value<double?> pesoKg,
      Value<String> medicamentosJson,
      Value<DateTime> createdAt,
      Value<DateTime> updatedAt,
      Value<DateTime?> deletedAt,
      Value<int> rowid,
    });

class $$LocalDailyLogsTableFilterComposer
    extends Composer<_$AppDatabase, $LocalDailyLogsTable> {
  $$LocalDailyLogsTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get ownerId => $composableBuilder(
    column: $table.ownerId,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get data => $composableBuilder(
    column: $table.data,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get humorJson => $composableBuilder(
    column: $table.humorJson,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get humorIntensidade => $composableBuilder(
    column: $table.humorIntensidade,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get doresJson => $composableBuilder(
    column: $table.doresJson,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get sensacoesJson => $composableBuilder(
    column: $table.sensacoesJson,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get desejo => $composableBuilder(
    column: $table.desejo,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get vontadesJson => $composableBuilder(
    column: $table.vontadesJson,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<double> get tempBasal => $composableBuilder(
    column: $table.tempBasal,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get testeLh => $composableBuilder(
    column: $table.testeLh,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<double> get pesoKg => $composableBuilder(
    column: $table.pesoKg,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get medicamentosJson => $composableBuilder(
    column: $table.medicamentosJson,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get deletedAt => $composableBuilder(
    column: $table.deletedAt,
    builder: (column) => ColumnFilters(column),
  );
}

class $$LocalDailyLogsTableOrderingComposer
    extends Composer<_$AppDatabase, $LocalDailyLogsTable> {
  $$LocalDailyLogsTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get ownerId => $composableBuilder(
    column: $table.ownerId,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get data => $composableBuilder(
    column: $table.data,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get humorJson => $composableBuilder(
    column: $table.humorJson,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get humorIntensidade => $composableBuilder(
    column: $table.humorIntensidade,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get doresJson => $composableBuilder(
    column: $table.doresJson,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get sensacoesJson => $composableBuilder(
    column: $table.sensacoesJson,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get desejo => $composableBuilder(
    column: $table.desejo,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get vontadesJson => $composableBuilder(
    column: $table.vontadesJson,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<double> get tempBasal => $composableBuilder(
    column: $table.tempBasal,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get testeLh => $composableBuilder(
    column: $table.testeLh,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<double> get pesoKg => $composableBuilder(
    column: $table.pesoKg,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get medicamentosJson => $composableBuilder(
    column: $table.medicamentosJson,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get deletedAt => $composableBuilder(
    column: $table.deletedAt,
    builder: (column) => ColumnOrderings(column),
  );
}

class $$LocalDailyLogsTableAnnotationComposer
    extends Composer<_$AppDatabase, $LocalDailyLogsTable> {
  $$LocalDailyLogsTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get ownerId =>
      $composableBuilder(column: $table.ownerId, builder: (column) => column);

  GeneratedColumn<DateTime> get data =>
      $composableBuilder(column: $table.data, builder: (column) => column);

  GeneratedColumn<String> get humorJson =>
      $composableBuilder(column: $table.humorJson, builder: (column) => column);

  GeneratedColumn<int> get humorIntensidade => $composableBuilder(
    column: $table.humorIntensidade,
    builder: (column) => column,
  );

  GeneratedColumn<String> get doresJson =>
      $composableBuilder(column: $table.doresJson, builder: (column) => column);

  GeneratedColumn<String> get sensacoesJson => $composableBuilder(
    column: $table.sensacoesJson,
    builder: (column) => column,
  );

  GeneratedColumn<String> get desejo =>
      $composableBuilder(column: $table.desejo, builder: (column) => column);

  GeneratedColumn<String> get vontadesJson => $composableBuilder(
    column: $table.vontadesJson,
    builder: (column) => column,
  );

  GeneratedColumn<double> get tempBasal =>
      $composableBuilder(column: $table.tempBasal, builder: (column) => column);

  GeneratedColumn<String> get testeLh =>
      $composableBuilder(column: $table.testeLh, builder: (column) => column);

  GeneratedColumn<double> get pesoKg =>
      $composableBuilder(column: $table.pesoKg, builder: (column) => column);

  GeneratedColumn<String> get medicamentosJson => $composableBuilder(
    column: $table.medicamentosJson,
    builder: (column) => column,
  );

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);

  GeneratedColumn<DateTime> get deletedAt =>
      $composableBuilder(column: $table.deletedAt, builder: (column) => column);
}

class $$LocalDailyLogsTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $LocalDailyLogsTable,
          LocalDailyLog,
          $$LocalDailyLogsTableFilterComposer,
          $$LocalDailyLogsTableOrderingComposer,
          $$LocalDailyLogsTableAnnotationComposer,
          $$LocalDailyLogsTableCreateCompanionBuilder,
          $$LocalDailyLogsTableUpdateCompanionBuilder,
          (
            LocalDailyLog,
            BaseReferences<_$AppDatabase, $LocalDailyLogsTable, LocalDailyLog>,
          ),
          LocalDailyLog,
          PrefetchHooks Function()
        > {
  $$LocalDailyLogsTableTableManager(
    _$AppDatabase db,
    $LocalDailyLogsTable table,
  ) : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$LocalDailyLogsTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$LocalDailyLogsTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$LocalDailyLogsTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> ownerId = const Value.absent(),
                Value<DateTime> data = const Value.absent(),
                Value<String> humorJson = const Value.absent(),
                Value<int?> humorIntensidade = const Value.absent(),
                Value<String> doresJson = const Value.absent(),
                Value<String> sensacoesJson = const Value.absent(),
                Value<String?> desejo = const Value.absent(),
                Value<String> vontadesJson = const Value.absent(),
                Value<double?> tempBasal = const Value.absent(),
                Value<String?> testeLh = const Value.absent(),
                Value<double?> pesoKg = const Value.absent(),
                Value<String> medicamentosJson = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<DateTime?> deletedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalDailyLogsCompanion(
                id: id,
                ownerId: ownerId,
                data: data,
                humorJson: humorJson,
                humorIntensidade: humorIntensidade,
                doresJson: doresJson,
                sensacoesJson: sensacoesJson,
                desejo: desejo,
                vontadesJson: vontadesJson,
                tempBasal: tempBasal,
                testeLh: testeLh,
                pesoKg: pesoKg,
                medicamentosJson: medicamentosJson,
                createdAt: createdAt,
                updatedAt: updatedAt,
                deletedAt: deletedAt,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                required String ownerId,
                required DateTime data,
                Value<String> humorJson = const Value.absent(),
                Value<int?> humorIntensidade = const Value.absent(),
                Value<String> doresJson = const Value.absent(),
                Value<String> sensacoesJson = const Value.absent(),
                Value<String?> desejo = const Value.absent(),
                Value<String> vontadesJson = const Value.absent(),
                Value<double?> tempBasal = const Value.absent(),
                Value<String?> testeLh = const Value.absent(),
                Value<double?> pesoKg = const Value.absent(),
                Value<String> medicamentosJson = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<DateTime?> deletedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalDailyLogsCompanion.insert(
                id: id,
                ownerId: ownerId,
                data: data,
                humorJson: humorJson,
                humorIntensidade: humorIntensidade,
                doresJson: doresJson,
                sensacoesJson: sensacoesJson,
                desejo: desejo,
                vontadesJson: vontadesJson,
                tempBasal: tempBasal,
                testeLh: testeLh,
                pesoKg: pesoKg,
                medicamentosJson: medicamentosJson,
                createdAt: createdAt,
                updatedAt: updatedAt,
                deletedAt: deletedAt,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$LocalDailyLogsTable, LocalDailyLog>(table),
                  BaseReferences<
                    _$AppDatabase,
                    $LocalDailyLogsTable,
                    LocalDailyLog
                  >(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback: null,
        ),
      );
}

typedef $$LocalDailyLogsTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $LocalDailyLogsTable,
      LocalDailyLog,
      $$LocalDailyLogsTableFilterComposer,
      $$LocalDailyLogsTableOrderingComposer,
      $$LocalDailyLogsTableAnnotationComposer,
      $$LocalDailyLogsTableCreateCompanionBuilder,
      $$LocalDailyLogsTableUpdateCompanionBuilder,
      (
        LocalDailyLog,
        BaseReferences<_$AppDatabase, $LocalDailyLogsTable, LocalDailyLog>,
      ),
      LocalDailyLog,
      PrefetchHooks Function()
    >;
typedef $$LocalPrivateNotesTableCreateCompanionBuilder =
    LocalPrivateNotesCompanion Function({
      required String id,
      required String ownerId,
      required DateTime data,
      required String texto,
      Value<bool> compartilhada,
      Value<DateTime> createdAt,
      Value<DateTime> updatedAt,
      Value<DateTime?> deletedAt,
      Value<int> rowid,
    });
typedef $$LocalPrivateNotesTableUpdateCompanionBuilder =
    LocalPrivateNotesCompanion Function({
      Value<String> id,
      Value<String> ownerId,
      Value<DateTime> data,
      Value<String> texto,
      Value<bool> compartilhada,
      Value<DateTime> createdAt,
      Value<DateTime> updatedAt,
      Value<DateTime?> deletedAt,
      Value<int> rowid,
    });

class $$LocalPrivateNotesTableFilterComposer
    extends Composer<_$AppDatabase, $LocalPrivateNotesTable> {
  $$LocalPrivateNotesTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get ownerId => $composableBuilder(
    column: $table.ownerId,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get data => $composableBuilder(
    column: $table.data,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get texto => $composableBuilder(
    column: $table.texto,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<bool> get compartilhada => $composableBuilder(
    column: $table.compartilhada,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get deletedAt => $composableBuilder(
    column: $table.deletedAt,
    builder: (column) => ColumnFilters(column),
  );
}

class $$LocalPrivateNotesTableOrderingComposer
    extends Composer<_$AppDatabase, $LocalPrivateNotesTable> {
  $$LocalPrivateNotesTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get ownerId => $composableBuilder(
    column: $table.ownerId,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get data => $composableBuilder(
    column: $table.data,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get texto => $composableBuilder(
    column: $table.texto,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<bool> get compartilhada => $composableBuilder(
    column: $table.compartilhada,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get deletedAt => $composableBuilder(
    column: $table.deletedAt,
    builder: (column) => ColumnOrderings(column),
  );
}

class $$LocalPrivateNotesTableAnnotationComposer
    extends Composer<_$AppDatabase, $LocalPrivateNotesTable> {
  $$LocalPrivateNotesTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get ownerId =>
      $composableBuilder(column: $table.ownerId, builder: (column) => column);

  GeneratedColumn<DateTime> get data =>
      $composableBuilder(column: $table.data, builder: (column) => column);

  GeneratedColumn<String> get texto =>
      $composableBuilder(column: $table.texto, builder: (column) => column);

  GeneratedColumn<bool> get compartilhada => $composableBuilder(
    column: $table.compartilhada,
    builder: (column) => column,
  );

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);

  GeneratedColumn<DateTime> get deletedAt =>
      $composableBuilder(column: $table.deletedAt, builder: (column) => column);
}

class $$LocalPrivateNotesTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $LocalPrivateNotesTable,
          LocalPrivateNote,
          $$LocalPrivateNotesTableFilterComposer,
          $$LocalPrivateNotesTableOrderingComposer,
          $$LocalPrivateNotesTableAnnotationComposer,
          $$LocalPrivateNotesTableCreateCompanionBuilder,
          $$LocalPrivateNotesTableUpdateCompanionBuilder,
          (
            LocalPrivateNote,
            BaseReferences<
              _$AppDatabase,
              $LocalPrivateNotesTable,
              LocalPrivateNote
            >,
          ),
          LocalPrivateNote,
          PrefetchHooks Function()
        > {
  $$LocalPrivateNotesTableTableManager(
    _$AppDatabase db,
    $LocalPrivateNotesTable table,
  ) : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$LocalPrivateNotesTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$LocalPrivateNotesTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$LocalPrivateNotesTableAnnotationComposer(
                $db: db,
                $table: table,
              ),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> ownerId = const Value.absent(),
                Value<DateTime> data = const Value.absent(),
                Value<String> texto = const Value.absent(),
                Value<bool> compartilhada = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<DateTime?> deletedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalPrivateNotesCompanion(
                id: id,
                ownerId: ownerId,
                data: data,
                texto: texto,
                compartilhada: compartilhada,
                createdAt: createdAt,
                updatedAt: updatedAt,
                deletedAt: deletedAt,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                required String ownerId,
                required DateTime data,
                required String texto,
                Value<bool> compartilhada = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<DateTime?> deletedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalPrivateNotesCompanion.insert(
                id: id,
                ownerId: ownerId,
                data: data,
                texto: texto,
                compartilhada: compartilhada,
                createdAt: createdAt,
                updatedAt: updatedAt,
                deletedAt: deletedAt,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$LocalPrivateNotesTable, LocalPrivateNote>(table),
                  BaseReferences<
                    _$AppDatabase,
                    $LocalPrivateNotesTable,
                    LocalPrivateNote
                  >(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback: null,
        ),
      );
}

typedef $$LocalPrivateNotesTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $LocalPrivateNotesTable,
      LocalPrivateNote,
      $$LocalPrivateNotesTableFilterComposer,
      $$LocalPrivateNotesTableOrderingComposer,
      $$LocalPrivateNotesTableAnnotationComposer,
      $$LocalPrivateNotesTableCreateCompanionBuilder,
      $$LocalPrivateNotesTableUpdateCompanionBuilder,
      (
        LocalPrivateNote,
        BaseReferences<
          _$AppDatabase,
          $LocalPrivateNotesTable,
          LocalPrivateNote
        >,
      ),
      LocalPrivateNote,
      PrefetchHooks Function()
    >;
typedef $$LocalSyncOutboxTableCreateCompanionBuilder =
    LocalSyncOutboxCompanion Function({
      required String mutationId,
      required String entity,
      required String entityId,
      required String operation,
      required String payloadJson,
      required DateTime clientUpdatedAt,
      Value<int> retryCount,
      Value<String?> lastError,
      Value<int> rowid,
    });
typedef $$LocalSyncOutboxTableUpdateCompanionBuilder =
    LocalSyncOutboxCompanion Function({
      Value<String> mutationId,
      Value<String> entity,
      Value<String> entityId,
      Value<String> operation,
      Value<String> payloadJson,
      Value<DateTime> clientUpdatedAt,
      Value<int> retryCount,
      Value<String?> lastError,
      Value<int> rowid,
    });

class $$LocalSyncOutboxTableFilterComposer
    extends Composer<_$AppDatabase, $LocalSyncOutboxTable> {
  $$LocalSyncOutboxTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get mutationId => $composableBuilder(
    column: $table.mutationId,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get entity => $composableBuilder(
    column: $table.entity,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get entityId => $composableBuilder(
    column: $table.entityId,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get operation => $composableBuilder(
    column: $table.operation,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get payloadJson => $composableBuilder(
    column: $table.payloadJson,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get clientUpdatedAt => $composableBuilder(
    column: $table.clientUpdatedAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get retryCount => $composableBuilder(
    column: $table.retryCount,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get lastError => $composableBuilder(
    column: $table.lastError,
    builder: (column) => ColumnFilters(column),
  );
}

class $$LocalSyncOutboxTableOrderingComposer
    extends Composer<_$AppDatabase, $LocalSyncOutboxTable> {
  $$LocalSyncOutboxTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get mutationId => $composableBuilder(
    column: $table.mutationId,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get entity => $composableBuilder(
    column: $table.entity,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get entityId => $composableBuilder(
    column: $table.entityId,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get operation => $composableBuilder(
    column: $table.operation,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get payloadJson => $composableBuilder(
    column: $table.payloadJson,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get clientUpdatedAt => $composableBuilder(
    column: $table.clientUpdatedAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get retryCount => $composableBuilder(
    column: $table.retryCount,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get lastError => $composableBuilder(
    column: $table.lastError,
    builder: (column) => ColumnOrderings(column),
  );
}

class $$LocalSyncOutboxTableAnnotationComposer
    extends Composer<_$AppDatabase, $LocalSyncOutboxTable> {
  $$LocalSyncOutboxTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get mutationId => $composableBuilder(
    column: $table.mutationId,
    builder: (column) => column,
  );

  GeneratedColumn<String> get entity =>
      $composableBuilder(column: $table.entity, builder: (column) => column);

  GeneratedColumn<String> get entityId =>
      $composableBuilder(column: $table.entityId, builder: (column) => column);

  GeneratedColumn<String> get operation =>
      $composableBuilder(column: $table.operation, builder: (column) => column);

  GeneratedColumn<String> get payloadJson => $composableBuilder(
    column: $table.payloadJson,
    builder: (column) => column,
  );

  GeneratedColumn<DateTime> get clientUpdatedAt => $composableBuilder(
    column: $table.clientUpdatedAt,
    builder: (column) => column,
  );

  GeneratedColumn<int> get retryCount => $composableBuilder(
    column: $table.retryCount,
    builder: (column) => column,
  );

  GeneratedColumn<String> get lastError =>
      $composableBuilder(column: $table.lastError, builder: (column) => column);
}

class $$LocalSyncOutboxTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $LocalSyncOutboxTable,
          LocalSyncOutboxData,
          $$LocalSyncOutboxTableFilterComposer,
          $$LocalSyncOutboxTableOrderingComposer,
          $$LocalSyncOutboxTableAnnotationComposer,
          $$LocalSyncOutboxTableCreateCompanionBuilder,
          $$LocalSyncOutboxTableUpdateCompanionBuilder,
          (
            LocalSyncOutboxData,
            BaseReferences<
              _$AppDatabase,
              $LocalSyncOutboxTable,
              LocalSyncOutboxData
            >,
          ),
          LocalSyncOutboxData,
          PrefetchHooks Function()
        > {
  $$LocalSyncOutboxTableTableManager(
    _$AppDatabase db,
    $LocalSyncOutboxTable table,
  ) : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$LocalSyncOutboxTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$LocalSyncOutboxTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$LocalSyncOutboxTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback:
              ({
                Value<String> mutationId = const Value.absent(),
                Value<String> entity = const Value.absent(),
                Value<String> entityId = const Value.absent(),
                Value<String> operation = const Value.absent(),
                Value<String> payloadJson = const Value.absent(),
                Value<DateTime> clientUpdatedAt = const Value.absent(),
                Value<int> retryCount = const Value.absent(),
                Value<String?> lastError = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalSyncOutboxCompanion(
                mutationId: mutationId,
                entity: entity,
                entityId: entityId,
                operation: operation,
                payloadJson: payloadJson,
                clientUpdatedAt: clientUpdatedAt,
                retryCount: retryCount,
                lastError: lastError,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String mutationId,
                required String entity,
                required String entityId,
                required String operation,
                required String payloadJson,
                required DateTime clientUpdatedAt,
                Value<int> retryCount = const Value.absent(),
                Value<String?> lastError = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => LocalSyncOutboxCompanion.insert(
                mutationId: mutationId,
                entity: entity,
                entityId: entityId,
                operation: operation,
                payloadJson: payloadJson,
                clientUpdatedAt: clientUpdatedAt,
                retryCount: retryCount,
                lastError: lastError,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$LocalSyncOutboxTable, LocalSyncOutboxData>(
                    table,
                  ),
                  BaseReferences<
                    _$AppDatabase,
                    $LocalSyncOutboxTable,
                    LocalSyncOutboxData
                  >(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback: null,
        ),
      );
}

typedef $$LocalSyncOutboxTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $LocalSyncOutboxTable,
      LocalSyncOutboxData,
      $$LocalSyncOutboxTableFilterComposer,
      $$LocalSyncOutboxTableOrderingComposer,
      $$LocalSyncOutboxTableAnnotationComposer,
      $$LocalSyncOutboxTableCreateCompanionBuilder,
      $$LocalSyncOutboxTableUpdateCompanionBuilder,
      (
        LocalSyncOutboxData,
        BaseReferences<
          _$AppDatabase,
          $LocalSyncOutboxTable,
          LocalSyncOutboxData
        >,
      ),
      LocalSyncOutboxData,
      PrefetchHooks Function()
    >;

class $AppDatabaseManager {
  final _$AppDatabase _db;
  $AppDatabaseManager(this._db);
  $$LocalUsersTableTableManager get localUsers =>
      $$LocalUsersTableTableManager(_db, _db.localUsers);
  $$LocalConsentsTableTableManager get localConsents =>
      $$LocalConsentsTableTableManager(_db, _db.localConsents);
  $$LocalCoupleLinksTableTableManager get localCoupleLinks =>
      $$LocalCoupleLinksTableTableManager(_db, _db.localCoupleLinks);
  $$LocalSharePermissionsTableTableManager get localSharePermissions =>
      $$LocalSharePermissionsTableTableManager(_db, _db.localSharePermissions);
  $$LocalCyclesTableTableManager get localCycles =>
      $$LocalCyclesTableTableManager(_db, _db.localCycles);
  $$LocalContraceptivesTableTableManager get localContraceptives =>
      $$LocalContraceptivesTableTableManager(_db, _db.localContraceptives);
  $$LocalDailyLogsTableTableManager get localDailyLogs =>
      $$LocalDailyLogsTableTableManager(_db, _db.localDailyLogs);
  $$LocalPrivateNotesTableTableManager get localPrivateNotes =>
      $$LocalPrivateNotesTableTableManager(_db, _db.localPrivateNotes);
  $$LocalSyncOutboxTableTableManager get localSyncOutbox =>
      $$LocalSyncOutboxTableTableManager(_db, _db.localSyncOutbox);
}
