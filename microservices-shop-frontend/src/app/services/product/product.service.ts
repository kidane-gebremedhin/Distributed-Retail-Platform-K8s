import {Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {Product} from "../../model/product";

@Injectable({
  providedIn: 'root'
})
export class ProductService {

  constructor(private httpClient: HttpClient) {
  }

  getProducts(): Observable<Array<Product>> {
    return this.httpClient.get<Array<Product>>('http://localhost:8080/api/product');
  }

  createProduct(product: Product): Observable<Product> {
    this.httpClient.post<Product>('http://localhost:8080/api/inventory', product).subscribe(inventory => {
      console.log("Inventory created");
      console.log(inventory);
    });
    return this.httpClient.post<Product>('http://localhost:8080/api/product', product);
  }
}
