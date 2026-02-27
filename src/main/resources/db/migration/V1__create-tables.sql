create table perfiles(
    id bigint not null auto_increment,
    nombre varchar(100) not null unique,
    primary key(id)
);

create table usuarios(
    id bigint not null auto_increment,
    nombre varchar(100) not null,
    correo_electronico varchar(100) not null unique,
    contrasena varchar(300) not null,
    primary key(id)
);

create table perfiles_usuarios(
    usuario_id bigint not null,
    perfil_id bigint not null,
    primary key(usuario_id, perfil_id),
    constraint fk_usuarios_perfiles_usuario_id foreign key(usuario_id) references usuarios(id),
    constraint fk_usuarios_perfiles_perfil_id foreign key(perfil_id) references perfiles(id)
);

create table cursos(
    id bigint not null auto_increment,
    nombre varchar(100) not null,
    categoria varchar(100) not null,
    primary key(id)
);

create table topicos(
    id bigint not null auto_increment,
    titulo varchar(200) not null unique,
    mensaje text not null,
    fecha_creacion datetime not null,
    status varchar(50) not null,
    autor_id bigint not null,
    curso_id bigint not null,
    primary key(id),
    constraint fk_topicos_autor_id foreign key(autor_id) references usuarios(id),
    constraint fk_topicos_curso_id foreign key(curso_id) references cursos(id)
);

create table respuestas(
    id bigint not null auto_increment,
    mensaje text not null,
    topico_id bigint not null,
    fecha_creacion datetime not null,
    autor_id bigint not null,
    solucion tinyint not null,
    primary key(id),
    constraint fk_respuestas_topico_id foreign key(topico_id) references topicos(id),
    constraint fk_respuestas_autor_id foreign key(autor_id) references usuarios(id)
);
