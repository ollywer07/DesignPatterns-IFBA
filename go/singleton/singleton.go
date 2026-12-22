package singleton

import (
	"sync"

	"designpatterns/linguagens"
)

// As fábricas abaixo espelham Singleton/src/JavaFactory.java e CFactory.java:
// a primeira chamada cria o objeto e as seguintes devolvem o mesmo.

var (
	javaOnce sync.Once
	cOnce    sync.Once
	javaFab  *linguagens.JavaFactory
	cFab     *linguagens.CFactory
)

func Java() *linguagens.JavaFactory {
	javaOnce.Do(func() {
		javaFab = linguagens.NewJavaFactory()
	})
	return javaFab
}

func C() *linguagens.CFactory {
	cOnce.Do(func() {
		cFab = linguagens.NewCFactory()
	})
	return cFab
}
