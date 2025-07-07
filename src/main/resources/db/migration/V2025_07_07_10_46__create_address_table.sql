CREATE TABLE address(
	id SERIAL  NOT NULL PRIMARY KEY,
	cep varchar(255) NOT NULL,
	numero varchar(255) NOT NULL,
	complemento varchar(255) NOT NULL,
	FOREIGN KEY (id) REFERENCES users(id)
)