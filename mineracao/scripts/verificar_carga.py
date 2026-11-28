"""Verificação offline dos arquivos de carga (não substitui os testes Maven/JPA)."""
import json
import unicodedata
from pathlib import Path
from decimal import Decimal
from collections import Counter
from datetime import datetime

base = Path(__file__).resolve().parents[1] / 'src/main/resources/carga'
def ler(nome):
    return json.loads((base / (nome + '.json')).read_text(encoding='utf-8'), parse_float=Decimal)
def normalizar(texto):
    return '_'.join(''.join(c for c in unicodedata.normalize('NFD', texto) if not unicodedata.combining(c)).upper().split())
def indexar(dados, chave='id'):
    resultado = {r[chave]: r for r in dados}
    assert len(resultado) == len(dados), 'ID duplicado'
    return resultado

minas = indexar(ler('Minas'))
clientes = indexar(ler('Cliente'))
produtos = indexar(ler('Produto'))
pedidos = indexar(ler('Pedido'))
itens = indexar(ler('ItemPedido'), 'ID')
assert [len(x) for x in (minas, clientes, produtos, pedidos, itens)] == [20, 100, 7, 1163, 1163]
por_mineral = {normalizar(p['nome']): p for p in produtos.values()}
assert len(por_mineral) == len(produtos)
for c in clientes.values():
    assert pedidos[c['idPedido']]['idCliente'] == c['id']
subtotais = Counter()
for i in itens.values():
    assert i['idPedido'] in pedidos and i['idMina'] in minas
    assert normalizar(minas[i['idMina']]['mineralPrincipal']) in por_mineral
    assert i['unidadePedido'] == 'TONELADA' and i['unidadeMedidaAtual'] == 'GRAMA'
    assert i['pesoPedido'] > 0 and i['pesagemUnidadePrecoAtual'] == 100 and i['precoAtual'] >= 0
    subtotais[i['idPedido']] += i['pesoPedido'] * 1_000_000 * i['precoAtual'] / i['pesagemUnidadePrecoAtual']
for p in pedidos.values():
    assert p['idCliente'] in clientes
    assert p['id'] in subtotais and p['total'] == subtotais[p['id']]
    assert p['frete'] >= 0
    assert (p['status'] == 'entregue') == (p['dataEntrega'] is not None)
    if p['dataEntrega']:
        assert datetime.fromisoformat(p['dataEntrega']) >= datetime.fromisoformat(p['dataPedido'])
    else:
        datetime.fromisoformat(p['dataPedido'])
print('OK: 2.453 registros; IDs únicos, referências válidas e 1.163 subtotais conferidos.')
print('Status:', dict(Counter(p['status'] for p in pedidos.values())))
print('PD0001: subtotal =', subtotais['PD0001'], '; total com frete =', subtotais['PD0001'] + pedidos['PD0001']['frete'])
