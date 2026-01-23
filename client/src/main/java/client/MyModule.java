/*
 * Copyright 2021 Delft University of Technology
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package client;

import ShoppingList.ShopIngredientsCtrl;
import ShoppingList.ShoppingListCtrl;
import client.utils.ConfigUtils;
import client.utils.ServerUtils;
import com.google.inject.Binder;
import com.google.inject.Module;
import com.google.inject.Scopes;

public class MyModule implements Module {

    @Override
    public void configure(Binder binder) {
        //Core utilities
        binder.bind(ConfigUtils.class).in(Scopes.SINGLETON);
        binder.bind(ServerUtils.class).in(Scopes.SINGLETON);

        //Controllers
        binder.bind(PrimaryCtrl.class).in(Scopes.SINGLETON );
        binder.bind(LoginCtrl.class).in(Scopes.SINGLETON);
        binder.bind(MainSceneCtrl.class).in(Scopes.SINGLETON);
        binder.bind(SignUpCtrl.class).in(Scopes.SINGLETON);
        binder.bind(UserManagementCtrl.class).in(Scopes.SINGLETON);
        binder.bind(RecipePopupCtrl.class).in(Scopes.SINGLETON);
        binder.bind(AddRecipeCtrl.class).in(Scopes.SINGLETON);
        binder.bind(AddUnitCtrl.class).in(Scopes.SINGLETON);
        binder.bind(IngredientManagerCtrl.class).in(Scopes.SINGLETON);
        binder.bind(AddIngredientCtrl.class).in(Scopes.SINGLETON);
        binder.bind(OrderCtrl.class).in(Scopes.SINGLETON);
        binder.bind(FilterCtrl.class).in(Scopes.SINGLETON);
        binder.bind(ShoppingListCtrl.class).in(Scopes.SINGLETON);

        binder.bind(ShopIngredientsCtrl.class).in(Scopes.SINGLETON);
        binder.bind(client.ShoppingList.AddToShoppingAndPantryCtrl.class).in(Scopes.SINGLETON);
    }
}